package com.lcs.daruma;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noFields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noMethods;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaCall;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import jakarta.validation.constraints.Size;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.ZoneId;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;

/**
 * Every structural rule of Daruma's API, checked on the production classes. A new rule lands in the commit that makes
 * the code comply, so this class is never red on {@code main}.
 */
@AnalyzeClasses(packages = "com.lcs.daruma", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    private static final String ROOT = "com.lcs.daruma";

    private static final String FEATURES =
            "[night|sleep|checkin|training|reading|profile|character|account|agenda|mcp]";

    @ArchTest
    static final ArchRule controllersNeverAccessRepositories = noClasses()
            .that()
            .areAnnotatedWith(RestController.class)
            .or()
            .areAnnotatedWith(Controller.class)
            .should()
            .dependOnClassesThat()
            .resideInAPackage(ROOT + ".*.repository")
            .because("a controller delegates to a service, which owns the repositories");

    @ArchTest
    static final ArchRule constructorInjectionOnly = noFields()
            .should()
            .beAnnotatedWith(Autowired.class)
            .orShould()
            .beAnnotatedWith("jakarta.inject.Inject")
            .orShould()
            .beAnnotatedWith("jakarta.annotation.Resource")
            .orShould()
            .beAnnotatedWith(Value.class)
            .because("dependencies and configuration arrive through the constructor");

    /**
     * The layers a feature may reach in another feature. Another feature's response is reachable only from a
     * response, which embeds it; a service asks the owner's service instead.
     */
    private static final Set<String> CROSS_FEATURE_LAYERS = Set.of("service", "model");

    /**
     * The {@code mcp} feature adapts the other features to Claude's tools, as their controllers adapt them to HTTP:
     * it builds their requests and reads their responses, so it reaches those layers too (never a repository, a
     * controller or an exception).
     */
    private static final Set<String> ADAPTER_LAYERS = Set.of("service", "model", "request", "response");

    private static final String ADAPTER_FEATURE = "mcp";

    private static final String RESPONSE_LAYER = "response";

    /** A class of a feature: group 1 is the root and feature, group 2 the layer. */
    private static final Pattern FEATURE_LAYER = Pattern.compile("(" + Pattern.quote(ROOT)
            + "\\.(?:night|sleep|checkin|training|reading|profile|character|account|agenda|mcp))"
            + "\\.([a-z]+)(\\..*)?");

    @ArchTest
    static final ArchRule packagesFollowTheFeatureLayout = classes()
            .should()
            .resideInAnyPackage(
                    ROOT,
                    ROOT + ".shared.[config|error|security|web]",
                    ROOT + "." + FEATURES + ".[controller|service|repository|model|request|response|exception|config]",
                    ROOT + ".mcp.tool")
            .because("every feature uses the same layer sub-packages, and only the ones it needs");

    @ArchTest
    static final ArchRule featuresMeetThroughTheirServicesAndModels = classes()
            .that()
            .resideInAnyPackage(ROOT + "." + FEATURES + "..")
            .should(onlyReachOtherFeaturesThrough(CROSS_FEATURE_LAYERS))
            .because("a feature's controllers, requests, exceptions and configuration are its own, and its "
                    + "responses are embedded only by other responses");

    @ArchTest
    static final ArchRule sharedDependsOnNoFeature = noClasses()
            .that()
            .resideInAnyPackage(ROOT + ".shared..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage(ROOT + "." + FEATURES + "..")
            .because("every feature builds on shared, so shared cannot know any of them");

    @ArchTest
    static final ArchRule noIllegalArgumentAsUserError = noClasses()
            .should()
            .callConstructorWhere(JavaCall.Predicates.target(
                            com.tngtech.archunit.core.domain.properties.HasOwner.Predicates.With.owner(
                                    JavaClass.Predicates.assignableTo(IllegalArgumentException.class)))
                    .and(inSourceCode()))
            .because("a user error is a named exception with its own problem type; an escaped "
                    + "IllegalArgumentException answers 500");

    @ArchTest
    static final ArchRule modelsTakeDomainValuesOnly = noClasses()
            .that()
            .resideInAnyPackage(ROOT + ".*.model")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage(
                    ROOT + ".*.service",
                    ROOT + ".*.repository",
                    ROOT + ".*.request",
                    ROOT + ".*.response",
                    ROOT + ".shared.security",
                    "org.springframework.security..")
            .because("an aggregate's rules hold on every entry path (HTTP, a connector) only if it "
                    + "takes domain values and reaches no use case");

    @ArchTest
    static final ArchRule dtosAreRecords = classes()
            .that()
            .resideInAnyPackage(ROOT + ".*.request", ROOT + ".*.response")
            .and()
            .arePublic()
            .should()
            .beRecords()
            .because("requests and responses are immutable");

    @ArchTest
    static final ArchRule requestNamesMatchTheirPackage = classes()
            .that()
            .resideInAnyPackage(ROOT + ".*.request")
            .and()
            .arePublic()
            .should()
            .haveSimpleNameEndingWith("Request")
            .orShould()
            .haveSimpleNameEndingWith("Filter")
            .because("input is named CreateXxxRequest, UpdateXxxRequest or, for query parameters, XxxFilter");

    @ArchTest
    static final ArchRule responseNamesMatchTheirPackage = classes()
            .that()
            .resideInAnyPackage(ROOT + ".*.response")
            .and()
            .arePublic()
            .should()
            .haveSimpleNameEndingWith("Response")
            .because("output is named XxxResponse or, embedded in another response, XxxSummaryResponse");

    @ArchTest
    static final ArchRule requestTextAndCollectionsAreBounded = fields().that()
            .areDeclaredInClassesThat()
            .resideInAnyPackage(ROOT + ".*.request")
            .and()
            .areNotStatic()
            .and()
            .haveRawType(DescribedPredicate.describe(
                    "a string, a collection or a map",
                    type -> type.isEquivalentTo(String.class)
                            || type.isAssignableTo(Collection.class)
                            || type.isAssignableTo(Map.class)))
            .should()
            .beAnnotatedWith(Size.class)
            .because("an unbounded input reaches the database or a loop; strings stop at their column length");

    @ArchTest
    static final ArchRule dtosKeepTheirComponentNames = noClasses()
            .that()
            .resideInAnyPackage(ROOT + ".*.request", ROOT + ".*.response")
            .should()
            .dependOnClassesThat()
            .haveFullyQualifiedName("com.fasterxml.jackson.annotation.JsonProperty")
            .because("a JSON property is named after its record component, so the contract reads like the code");

    @ArchTest
    static final ArchRule dtosDeclareNoNestedTypes = noClasses()
            .that()
            .resideInAnyPackage(ROOT + ".*.request", ROOT + ".*.response")
            .should()
            .beNestedClasses()
            .because("every DTO has its own file, so names never collide");

    @ArchTest
    static void dtoNamesAreUnique(JavaClasses classes) {
        Map<String, List<String>> byName = classes.stream()
                .filter(javaClass ->
                        javaClass.getPackageName().matches(Pattern.quote(ROOT) + "\\.\\w+\\.(request|response)"))
                .collect(Collectors.groupingBy(
                        JavaClass::getSimpleName, Collectors.mapping(JavaClass::getName, Collectors.toList())));

        assertThat(byName.values().stream().filter(names -> names.size() > 1).toList())
                .as("DTO simple names are unique across features")
                .isEmpty();
    }

    @ArchTest
    static final ArchRule timeComesFromTheInjectedClockInUtc = noClasses()
            .should()
            .callMethodWhere(machineClockCall().and(inSourceCode()))
            .because("instants are UTC and read from the injected Clock: now() without a Clock, "
                    + "ZoneId.systemDefault() and Clock.systemDefaultZone() depend on the machine zone");

    @ArchTest
    static void everyDarumaTransactionRunsOnDarumasTransactionManager(JavaClasses classes) {
        noClasses()
                .that()
                .areNotAnnotations()
                .should()
                .beAnnotatedWith(Transactional.class)
                .because("a plain @Transactional binds to the default transaction manager, so a Daruma write would "
                        + "run without a transaction on its own connection; use @DarumaTransactional")
                .check(classes);
        noMethods()
                .should()
                .beAnnotatedWith(Transactional.class)
                .because("a plain @Transactional binds to the default transaction manager; use @DarumaTransactional")
                .check(classes);
    }

    @ArchTest
    static final ArchRule darumaToolsAreNeverAnnotationScanned = noClasses()
            .should()
            .dependOnClassesThat()
            .haveFullyQualifiedName("org.springframework.ai.mcp.annotation.McpTool")
            .because("Daruma's tools are specifications on its own server, never annotated beans");

    private static ArchCondition<JavaClass> onlyReachOtherFeaturesThrough(Set<String> layers) {
        return new ArchCondition<>(
                "only reach other features through " + layers + ", or their responses from a " + "response") {
            @Override
            public void check(JavaClass origin, ConditionEvents events) {
                Matcher originMatcher = FEATURE_LAYER.matcher(origin.getPackageName());
                if (!originMatcher.matches()) {
                    return;
                }
                String originFeature = originMatcher.group(1);
                boolean fromResponse = RESPONSE_LAYER.equals(originMatcher.group(2));
                Set<String> reachable = originFeature.endsWith("." + ADAPTER_FEATURE) ? ADAPTER_LAYERS : layers;
                for (Dependency dependency : origin.getDirectDependenciesFromSelf()) {
                    Matcher target =
                            FEATURE_LAYER.matcher(dependency.getTargetClass().getPackageName());
                    if (target.matches()
                            && !target.group(1).equals(originFeature)
                            && !reachable.contains(target.group(2))
                            && !(fromResponse && RESPONSE_LAYER.equals(target.group(2)))) {
                        events.add(SimpleConditionEvent.violated(dependency, dependency.getDescription()));
                    }
                }
            }
        };
    }

    /** A {@code java.time} {@code now} that does not take a {@link Clock}, or a call that reads the machine zone. */
    private static DescribedPredicate<JavaCall<?>> machineClockCall() {
        return DescribedPredicate.describe("reads the machine clock or zone", call -> {
            String owner = call.getTargetOwner().getName();
            String name = call.getTarget().getName();
            List<String> parameters = call.getTarget().getRawParameterTypes().stream()
                    .map(JavaClass::getName)
                    .toList();
            boolean javaTime = owner.startsWith("java.time.");
            return (javaTime && name.equals("now") && !parameters.equals(List.of(Clock.class.getName())))
                    || (owner.equals(ZoneId.class.getName()) && name.equals("systemDefault"))
                    || (owner.equals(Clock.class.getName()) && name.equals("systemDefaultZone"))
                    || (owner.equals(TimeZone.class.getName()) && name.equals("getDefault"));
        });
    }

    /** Leaves out what the compiler generates, such as {@code $deserializeLambda$} of a serializable lambda. */
    private static DescribedPredicate<JavaCall<?>> inSourceCode() {
        return DescribedPredicate.describe(
                "in source code", call -> !call.getOrigin().getModifiers().contains(JavaModifier.SYNTHETIC));
    }

    /**
     * Each app is its own process with its own release: it meets the others through tokens and HTTP, never by
     * importing their code. Tests count, so a test helper cannot smuggle the other app's classes in.
     */
    @Test
    void importsNothingFromOtherApps() {
        JavaClasses withTests = new ClassFileImporter().importPackages(ROOT);

        noClasses()
                .that()
                .resideInAPackage(ROOT + "..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage("com.lcs.findraco..", "com.lcs.account..")
                .because("an app reaches another only through its public interface, never its code")
                .check(withTests);
    }

    /**
     * The warning-suppression annotation has source retention, so the bytecode ArchUnit reads never
     * shows it; the sources are scanned instead, tests included. Its name is split below so this
     * file does not match itself.
     */
    @Test
    void noSourceSuppressesWarnings() throws IOException {
        List<Path> offenders;
        try (Stream<Path> files = Files.walk(Path.of("src"))) {
            offenders = files.filter(path -> path.toString().endsWith(".java"))
                    .filter(ArchitectureTest::suppressesWarnings)
                    .toList();
        }

        assertThat(offenders)
                .as("a check that is wrong for the project is turned off once in pom.xml")
                .isEmpty();
    }

    /**
     * Tests do not mock our own classes: outcomes are checked against the real thing, and an external boundary gets a
     * hand-written fake. The one switch that makes that mechanical is that no test source uses Mockito at all.
     */
    @Test
    void noTestUsesMockito() throws IOException {
        List<Path> offenders;
        try (Stream<Path> files = Files.walk(Path.of("src/test"))) {
            offenders = files.filter(path -> path.toString().endsWith(".java"))
                    .filter(path -> !path.endsWith("ArchitectureTest.java"))
                    .filter(ArchitectureTest::usesMockito)
                    .toList();
        }

        assertThat(offenders)
                .as("write a fake for an external boundary; never mock our own classes")
                .isEmpty();
    }

    private static boolean usesMockito(Path source) {
        try {
            return Files.readString(source, StandardCharsets.UTF_8).contains("org." + "mockito");
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot read " + source, exception);
        }
    }

    private static boolean suppressesWarnings(Path source) {
        try {
            return Files.readString(source, StandardCharsets.UTF_8).contains("@" + "SuppressWarnings");
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot read " + source, exception);
        }
    }
}
