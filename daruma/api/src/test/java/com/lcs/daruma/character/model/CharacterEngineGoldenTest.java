package com.lcs.daruma.character.model;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.daruma.profile.model.Sex;
import com.lcs.daruma.reading.model.KnowledgeArea;
import com.lcs.daruma.training.model.Exercise;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/**
 * Fixed facts with their expected derived state, one entry per rules version. A change of any rule value without a bump
 * of {@code Rules.CURRENT.version()} changes the summary and fails this test; a bump has no entry and fails it too, so
 * the new expectation is written deliberately.
 */
class CharacterEngineGoldenTest {

    private static final Map<Integer, String> GOLDEN_MALE =
            Map.of(3, """
                    rules=3
                    energia=84.00 ALTA
                    fadiga=46.12 shown=true
                    estresse=75.00
                    saude=92.00
                    conditions=DOR_MUSCULAR/PEITO,DOR_MUSCULAR/COSTAS
                    vigor=55.95 Bom
                    forca=2.80 AGACHAMENTO_LIVRE:116.67:Novato@3.00,SUPINO_RETO_BARRA:81.67:Novato@2.60
                    resistencia=44.20 Bom@2.45
                    sabedoria=95/0
                    weeks=SLEEP:3/5 bal=2 streak=0,TRAINING:1/3 bal=0 streak=0,READING:3/5 bal=0 streak=0
                    rendimento=a:100.00,b:100.00,c:100.00
                    mood=ESTRESSADO
                    suggestions=[Evite treinar peito até 10/12., Evite treinar costas até 10/12., Faltam 2 treinos para a meta; dias livres: quinta-feira, sexta-feira, sábado, domingo., Faltam 2 dias de leitura para a meta., Seu despertar variou 66 min em média; regularidade é o que mais pesa no sono.]
                    """, 4, """
                    rules=4
                    energia=84.00 ALTA
                    fadiga=46.12 shown=true
                    estresse=75.00
                    saude=92.00
                    conditions=DOR_MUSCULAR/PEITO,DOR_MUSCULAR/COSTAS
                    vigor=55.95 Bom
                    forca=2.80 AGACHAMENTO_LIVRE:116.67:Novato@3.00,SUPINO_RETO_BARRA:81.67:Novato@2.60
                    resistencia=44.20 Bom@2.45
                    sabedoria=95/0
                    weeks=SLEEP:3/5 bal=2 streak=0,TRAINING:1/3 bal=0 streak=0,READING:3/5 bal=0 streak=0
                    rendimento=a:100.00,b:100.00,c:100.00
                    mood=ESTRESSADO
                    suggestions=[Evite treinar peito até hoje., Evite treinar costas até hoje., Faltam 2 treinos para a meta; dias livres qui, sex, sáb, dom., Faltam 2 dias de leitura para a meta., Seu despertar variou 66 min em média; regularidade é o que mais pesa no sono.]
                    """, 5, """
                    rules=5
                    energia=84.00 ALTA
                    fadiga=46.12 shown=true
                    estresse=75.00
                    saude=92.00
                    conditions=DOR_MUSCULAR/PEITO,DOR_MUSCULAR/COSTAS
                    vigor=55.95 Bom
                    forca=2.80 AGACHAMENTO_LIVRE:1.50:100.00x5:Novato@3.00,SUPINO_RETO_BARRA:1.05:70.00x5:Novato@2.60
                    resistencia=44.20 Bom@2.45
                    sabedoria=95/0
                    weeks=SLEEP:3/5 bal=2 streak=0,TRAINING:1/3 bal=0 streak=0,READING:3/5 bal=0 streak=0
                    rendimento=a:100.00,b:100.00,c:100.00
                    mood=ESTRESSADO
                    suggestions=[Evite treinar peito até hoje., Evite treinar costas até hoje., Faltam 2 treinos para a meta; dias livres qui, sex, sáb, dom., Faltam 2 dias de leitura para a meta., Seu despertar variou 66 min em média; regularidade é o que mais pesa no sono.]
                    """, 6, """
                    rules=6
                    energia=84.00 ALTA
                    fadiga=46.12 shown=true
                    estresse=75.00
                    saude=92.00
                    conditions=DOR_MUSCULAR/PEITO,DOR_MUSCULAR/COSTAS
                    vigor=55.95 Intermediário III@55.95
                    forca=Praticante I@43.92 AGACHAMENTO_LIVRE:1.50:100.00x5:Praticante I@49.88:102.50,SUPINO_RETO_BARRA:1.05:70.00x5:Praticante II@37.96:77.50
                    resistencia=44.20 Experiente III@69.00:44.90
                    sabedoria=95/95/0 Iniciante III@7.60
                    weeks=SLEEP:3/5 bal=2 streak=0,TRAINING:1/3 bal=0 streak=0,READING:3/5 bal=0 streak=0
                    rendimento=a:100.00,b:100.00,c:100.00
                    mood=ESTRESSADO
                    suggestions=[Evite treinar peito até hoje., Evite treinar costas até hoje., Faltam 2 treinos para a meta; dias livres qui, sex, sáb, dom., Faltam 2 dias de leitura para a meta., Seu despertar variou 66 min em média; regularidade é o que mais pesa no sono.]
                    """, 7, """
                    rules=7
                    energia=84.00 ALTA
                    fadiga=46.12 shown=true
                    estresse=75.00
                    saude=92.00
                    conditions=DOR_MUSCULAR/PEITO,DOR_MUSCULAR/COSTAS
                    vigor=55.95 Intermediário III@55.95
                    forca=Praticante I@43.92 AGACHAMENTO_LIVRE:1.50:100.00x5:Praticante I@49.88:102.50,SUPINO_RETO_BARRA:1.05:70.00x5:Praticante II@37.96:77.50
                    resistencia=44.20 Experiente III@69.00:44.90
                    sabedoria=95/95/0 Iniciante III@7.60
                    weeks=SLEEP:3/5 bal=2 streak=0,TRAINING:1/3 bal=0 streak=0,READING:3/5 bal=0 streak=0
                    rendimento=a:100.00,b:100.00,c:100.00
                    maturity=SLEEP:10 EM_FORMACAO +20,TRAINING:1 NOVO +9,READING:3 NOVO +7
                    mood=ESTRESSADO
                    suggestions=[Evite treinar peito até hoje., Evite treinar costas até hoje., Faltam 2 treinos para a meta; dias livres qui, sex, sáb, dom., Faltam 2 dias de leitura para a meta., Seu despertar variou 66 min em média; regularidade é o que mais pesa no sono.]
                    """, 8, """
                    rules=8
                    energia=84.00 ALTA
                    fadiga=46.12 shown=true
                    estresse=75.00
                    saude=92.00
                    conditions=DOR_MUSCULAR/PEITO,DOR_MUSCULAR/COSTAS
                    vigor=55.95 Intermediário III@55.95
                    forca=Praticante I@43.92 AGACHAMENTO_LIVRE:1.50:100.00x5:Praticante I@49.88:102.50,SUPINO_RETO_BARRA:1.05:70.00x5:Praticante II@37.96:77.50
                    resistencia=44.20 Experiente III@69.00:44.90
                    sabedoria=95/95/0 Iniciante III@7.60
                    weeks=SLEEP:3/5 bal=2 streak=0,TRAINING:1/3 bal=0 streak=0,READING:3/5 bal=0 streak=0
                    rendimento=a:100.00,b:100.00,c:100.00
                    maturity=SLEEP:10 EM_FORMACAO +20,TRAINING:1 NOVO +9,READING:3 NOVO +7
                    mood=ESTRESSADO
                    suggestions=[Evite treinar peito até hoje., Evite treinar costas até hoje., Faltam 2 treinos para a meta; dias livres qui, sex, sáb, dom., Faltam 2 dias de leitura para a meta., Seu despertar variou 66 min em média; regularidade é o que mais pesa no sono.]
                    questions=[]
                    """, 9, """
                    rules=9
                    energia=84.00 ALTA
                    fadiga=46.12 shown=true
                    estresse=75.00
                    saude=97.00
                    conditions=DOR_MUSCULAR/PEITO,DOR_MUSCULAR/COSTAS
                    vigor=55.95 Intermediário III@55.95
                    forca=Praticante I@43.92 AGACHAMENTO_LIVRE:1.50:100.00x5:Praticante I@49.88:102.50,SUPINO_RETO_BARRA:1.05:70.00x5:Praticante II@37.96:77.50
                    resistencia=44.20 Experiente III@69.00:44.90
                    sabedoria=95/95/0 Iniciante III@7.60
                    weeks=SLEEP:4/5 bal=1 streak=0,TRAINING:1/3 bal=0 streak=0,READING:3/5 bal=0 streak=0
                    rendimento=a:100.00,b:100.00,c:100.00
                    maturity=SLEEP:9 NOVO +1,TRAINING:1 NOVO +9,READING:3 NOVO +7
                    mood=ESTRESSADO
                    suggestions=[Evite treinar peito até hoje., Evite treinar costas até hoje., Faltam 2 treinos para a meta; dias livres qui, sex, sáb., Faltam 2 dias de leitura para a meta., Seu despertar variou 62 min em média; regularidade é o que mais pesa no sono.]
                    questions=[]
                    """);

    private static final Map<Integer, String> GOLDEN_FEMALE =
            Map.of(3, """
                    rules=3
                    energia=100.00 ALTA
                    fadiga=76.67 shown=true
                    estresse=91.67
                    saude=100.00
                    conditions=SOBRECARREGADO/null,DESCANSADO/null
                    vigor=96.43 Excelente
                    forca=3.23 AGACHAMENTO_LIVRE:74.67:Novato@2.83,SUPINO_RETO_BARRA:51.33:Intermediário@3.21,LEVANTAMENTO_TERRA:86.33:Intermediário@3.20,DESENVOLVIMENTO_BARRA:43.07:Intermediário@3.69
                    resistencia=38.00 Regular@1.56
                    sabedoria=0/0
                    weeks=SLEEP:3/5 bal=3 streak=3,TRAINING:3/4 bal=2 streak=2,READING:0/5 bal=0 streak=0
                    rendimento=f1:77.00,f10:110.00,f11:110.00,f12:110.00,f13:110.00,f14:110.00,f2:93.50,f3:93.50,f4:93.50,f5:93.50,f6:93.50,f7:93.50,f8:110.00,f9:110.00
                    mood=ESTRESSADO
                    suggestions=[Fadiga alta: troque o próximo treino pesado por descanso e priorize o sono., Falta 1 treino para a meta; dias livres: quinta-feira, sexta-feira, sábado, domingo., Faltam 5 dias de leitura para a meta.]
                    """, 4, """
                    rules=4
                    energia=100.00 ALTA
                    fadiga=76.67 shown=true
                    estresse=91.67
                    saude=100.00
                    conditions=SOBRECARREGADO/null,DESCANSADO/null
                    vigor=96.43 Excelente
                    forca=3.23 AGACHAMENTO_LIVRE:74.67:Novato@2.83,SUPINO_RETO_BARRA:51.33:Intermediário@3.21,LEVANTAMENTO_TERRA:86.33:Intermediário@3.20,DESENVOLVIMENTO_BARRA:43.07:Intermediário@3.69
                    resistencia=38.00 Regular@1.56
                    sabedoria=0/0
                    weeks=SLEEP:3/5 bal=3 streak=3,TRAINING:3/4 bal=2 streak=2,READING:0/5 bal=0 streak=0
                    rendimento=f1:77.00,f10:110.00,f11:110.00,f12:110.00,f13:110.00,f14:110.00,f2:93.50,f3:93.50,f4:93.50,f5:93.50,f6:93.50,f7:93.50,f8:110.00,f9:110.00
                    mood=ESTRESSADO
                    suggestions=[Fadiga alta: troque o próximo treino pesado por descanso e priorize o sono., Falta 1 treino para a meta; dias livres qui, sex, sáb, dom., Faltam 5 dias de leitura para a meta.]
                    """, 5, """
                    rules=5
                    energia=100.00 ALTA
                    fadiga=76.67 shown=true
                    estresse=91.67
                    saude=100.00
                    conditions=SOBRECARREGADO/null,DESCANSADO/null
                    vigor=96.43 Excelente
                    forca=3.23 AGACHAMENTO_LIVRE:1.17:64.00x5:Novato@2.83,SUPINO_RETO_BARRA:0.80:44.00x5:Intermediário@3.21,LEVANTAMENTO_TERRA:1.35:74.00x5:Intermediário@3.20,DESENVOLVIMENTO_BARRA:0.67:34.00x8:Intermediário@3.69
                    resistencia=38.00 Regular@1.56
                    sabedoria=0/0
                    weeks=SLEEP:3/5 bal=3 streak=3,TRAINING:3/4 bal=2 streak=2,READING:0/5 bal=0 streak=0
                    rendimento=f1:77.00,f10:110.00,f11:110.00,f12:110.00,f13:110.00,f14:110.00,f2:93.50,f3:93.50,f4:93.50,f5:93.50,f6:93.50,f7:93.50,f8:110.00,f9:110.00
                    mood=ESTRESSADO
                    suggestions=[Fadiga alta: troque o próximo treino pesado por descanso e priorize o sono., Falta 1 treino para a meta; dias livres qui, sex, sáb, dom., Faltam 5 dias de leitura para a meta.]
                    """, 6, """
                    rules=6
                    energia=100.00 ALTA
                    fadiga=76.67 shown=true
                    estresse=91.67
                    saude=100.00
                    conditions=SOBRECARREGADO/null,DESCANSADO/null
                    vigor=96.43 Mestre III@96.43
                    forca=Intermediário III@56.98 AGACHAMENTO_LIVRE:1.17:64.00x5:Praticante I@45.00:70.00,SUPINO_RETO_BARRA:0.80:44.00x5:Intermediário III@56.25:45.00,LEVANTAMENTO_TERRA:1.35:74.00x5:Intermediário III@55.94:77.50,DESENVOLVIMENTO_BARRA:0.67:34.00x8:Experiente III@70.75:35.00
                    resistencia=38.00 Intermediário IV@51.18:38.50
                    sabedoria=0/0/0 Iniciante IV@0.00
                    weeks=SLEEP:3/5 bal=3 streak=3,TRAINING:3/4 bal=2 streak=2,READING:0/5 bal=0 streak=0
                    rendimento=f1:77.00,f10:110.00,f11:110.00,f12:110.00,f13:110.00,f14:110.00,f2:93.50,f3:93.50,f4:93.50,f5:93.50,f6:93.50,f7:93.50,f8:110.00,f9:110.00
                    mood=ESTRESSADO
                    suggestions=[Fadiga alta: troque o próximo treino pesado por descanso e priorize o sono., Falta 1 treino para a meta; dias livres qui, sex, sáb, dom., Faltam 5 dias de leitura para a meta.]
                    """, 7, """
                    rules=7
                    energia=100.00 ALTA
                    fadiga=76.67 shown=true
                    estresse=91.67
                    saude=100.00
                    conditions=SOBRECARREGADO/null,DESCANSADO/null
                    vigor=96.43 Mestre III@96.43
                    forca=Intermediário III@56.98 AGACHAMENTO_LIVRE:1.17:64.00x5:Praticante I@45.00:70.00,SUPINO_RETO_BARRA:0.80:44.00x5:Intermediário III@56.25:45.00,LEVANTAMENTO_TERRA:1.35:74.00x5:Intermediário III@55.94:77.50,DESENVOLVIMENTO_BARRA:0.67:34.00x8:Experiente III@70.75:35.00
                    resistencia=38.00 Intermediário IV@51.18:38.50
                    sabedoria=0/0/0 Iniciante IV@0.00
                    weeks=SLEEP:3/5 bal=3 streak=3,TRAINING:3/4 bal=2 streak=2,READING:0/5 bal=0 streak=0
                    rendimento=f1:77.00,f10:110.00,f11:110.00,f12:110.00,f13:110.00,f14:110.00,f2:93.50,f3:93.50,f4:93.50,f5:93.50,f6:93.50,f7:93.50,f8:110.00,f9:110.00
                    maturity=SLEEP:25 EM_FORMACAO +5,TRAINING:14 EM_FORMACAO +16,READING:0 NOVO +10
                    mood=ESTRESSADO
                    suggestions=[Fadiga alta: troque o próximo treino pesado por descanso e priorize o sono., Falta 1 treino para a meta; dias livres qui, sex, sáb, dom., Faltam 5 dias de leitura para a meta.]
                    """, 8, """
                    rules=8
                    energia=100.00 ALTA
                    fadiga=76.67 shown=true
                    estresse=91.67
                    saude=100.00
                    conditions=SOBRECARREGADO/null,DESCANSADO/null
                    vigor=96.43 Mestre III@96.43
                    forca=Intermediário III@56.98 AGACHAMENTO_LIVRE:1.17:64.00x5:Praticante I@45.00:70.00,SUPINO_RETO_BARRA:0.80:44.00x5:Intermediário III@56.25:45.00,LEVANTAMENTO_TERRA:1.35:74.00x5:Intermediário III@55.94:77.50,DESENVOLVIMENTO_BARRA:0.67:34.00x8:Experiente III@70.75:35.00
                    resistencia=38.00 Intermediário IV@51.18:38.50
                    sabedoria=0/0/0 Iniciante IV@0.00
                    weeks=SLEEP:3/5 bal=3 streak=3,TRAINING:3/4 bal=2 streak=2,READING:0/5 bal=0 streak=0
                    rendimento=f1:77.00,f10:110.00,f11:110.00,f12:110.00,f13:110.00,f14:110.00,f2:93.50,f3:93.50,f4:93.50,f5:93.50,f6:93.50,f7:93.50,f8:110.00,f9:110.00
                    maturity=SLEEP:25 EM_FORMACAO +5,TRAINING:14 EM_FORMACAO +16,READING:0 NOVO +10
                    mood=ESTRESSADO
                    suggestions=[Fadiga alta: troque o próximo treino pesado por descanso e priorize o sono., Falta 1 treino para a meta; dias livres qui, sex, sáb, dom., Faltam 5 dias de leitura para a meta.]
                    questions=[]
                    """, 9, """
                    rules=9
                    energia=100.00 ALTA
                    fadiga=76.67 shown=true
                    estresse=91.67
                    saude=100.00
                    conditions=SOBRECARREGADO/null,DESCANSADO/null
                    vigor=96.43 Mestre III@96.43
                    forca=Intermediário III@56.98 AGACHAMENTO_LIVRE:1.17:64.00x5:Praticante I@45.00:70.00,SUPINO_RETO_BARRA:0.80:44.00x5:Intermediário III@56.25:45.00,LEVANTAMENTO_TERRA:1.35:74.00x5:Intermediário III@55.94:77.50,DESENVOLVIMENTO_BARRA:0.67:34.00x8:Experiente III@70.75:35.00
                    resistencia=38.00 Intermediário IV@51.18:38.50
                    sabedoria=0/0/0 Iniciante IV@0.00
                    weeks=SLEEP:4/5 bal=3 streak=3,TRAINING:4/4 bal=1 streak=1,READING:0/5 bal=0 streak=0
                    rendimento=f1:77.00,f10:110.00,f11:110.00,f12:110.00,f13:110.00,f14:110.00,f2:93.50,f3:93.50,f4:93.50,f5:93.50,f6:93.50,f7:93.50,f8:110.00,f9:110.00
                    maturity=SLEEP:25 EM_FORMACAO +5,TRAINING:13 EM_FORMACAO +17,READING:0 NOVO +10
                    mood=ESTRESSADO
                    suggestions=[Fadiga alta: troque o próximo treino pesado por descanso e priorize o sono., Faltam 5 dias de leitura para a meta.]
                    questions=[]
                    """);

    private static final Map<Integer, String> GOLDEN_TIRED =
            Map.of(3, """
                    rules=3
                    energia=0.00 BAIXA
                    fadiga=18.20 shown=false
                    estresse=33.33
                    saude=94.00
                    conditions=PRIVADO_DE_SONO/null
                    vigor=89.29 Ótimo
                    forca=4.05 LEVANTAMENTO_TERRA:140.00:Intermediário@3.90,DESENVOLVIMENTO_BARRA:63.33:Avançado@4.19
                    resistencia=36.00 Regular@1.11
                    sabedoria=0/0
                    weeks=SLEEP:0/5 bal=2 streak=0,TRAINING:0/4 bal=0 streak=0,READING:0/5 bal=0 streak=0
                    rendimento=t1:110.00
                    mood=CANSADO
                    suggestions=[Energia baixa: mire 8 h de sono nas próximas noites., Faltam 4 treinos para a meta; dias livres: quinta-feira, sexta-feira, sábado, domingo., Faltam 5 dias de leitura para a meta., Seu despertar variou 90 min em média; regularidade é o que mais pesa no sono.]
                    """, 4, """
                    rules=4
                    energia=0.00 BAIXA
                    fadiga=18.20 shown=false
                    estresse=33.33
                    saude=94.00
                    conditions=PRIVADO_DE_SONO/null
                    vigor=89.29 Ótimo
                    forca=4.05 LEVANTAMENTO_TERRA:140.00:Intermediário@3.90,DESENVOLVIMENTO_BARRA:63.33:Avançado@4.19
                    resistencia=36.00 Regular@1.11
                    sabedoria=0/0
                    weeks=SLEEP:0/5 bal=2 streak=0,TRAINING:0/4 bal=0 streak=0,READING:0/5 bal=0 streak=0
                    rendimento=t1:110.00
                    mood=CANSADO
                    suggestions=[Energia baixa: mire 8 h de sono nas próximas noites., Faltam 4 treinos para a meta; dias livres qui, sex, sáb, dom., Faltam 5 dias de leitura para a meta., Seu despertar variou 90 min em média; regularidade é o que mais pesa no sono.]
                    """, 5, """
                    rules=5
                    energia=0.00 BAIXA
                    fadiga=18.20 shown=false
                    estresse=33.33
                    saude=94.00
                    conditions=PRIVADO_DE_SONO/null
                    vigor=89.29 Ótimo
                    forca=4.05 LEVANTAMENTO_TERRA:2.45:120.00x5:Intermediário@3.90,DESENVOLVIMENTO_BARRA:1.11:50.00x8:Avançado@4.19
                    resistencia=36.00 Regular@1.11
                    sabedoria=0/0
                    weeks=SLEEP:0/5 bal=2 streak=0,TRAINING:0/4 bal=0 streak=0,READING:0/5 bal=0 streak=0
                    rendimento=t1:110.00
                    mood=CANSADO
                    suggestions=[Energia baixa: mire 8 h de sono nas próximas noites., Faltam 4 treinos para a meta; dias livres qui, sex, sáb, dom., Faltam 5 dias de leitura para a meta., Seu despertar variou 90 min em média; regularidade é o que mais pesa no sono.]
                    """, 6, """
                    rules=6
                    energia=0.00 BAIXA
                    fadiga=18.20 shown=false
                    estresse=33.33
                    saude=94.00
                    conditions=PRIVADO_DE_SONO/null
                    vigor=89.29 Avançado II@89.29
                    forca=Experiente I@79.96 LEVANTAMENTO_TERRA:2.45:120.00x5:Experiente I@77.00:122.50,DESENVOLVIMENTO_BARRA:1.11:50.00x8:Avançado IV@82.92:52.50
                    resistencia=36.00 Praticante II@42.22:36.10
                    sabedoria=0/0/0 Iniciante IV@0.00
                    weeks=SLEEP:0/5 bal=2 streak=0,TRAINING:0/4 bal=0 streak=0,READING:0/5 bal=0 streak=0
                    rendimento=t1:110.00
                    mood=CANSADO
                    suggestions=[Energia baixa: mire 8 h de sono nas próximas noites., Faltam 4 treinos para a meta; dias livres qui, sex, sáb, dom., Faltam 5 dias de leitura para a meta., Seu despertar variou 90 min em média; regularidade é o que mais pesa no sono.]
                    """, 7, """
                    rules=7
                    energia=0.00 BAIXA
                    fadiga=18.20 shown=false
                    estresse=33.33
                    saude=94.00
                    conditions=PRIVADO_DE_SONO/null
                    vigor=89.29 Avançado II@89.29
                    forca=Experiente I@79.96 LEVANTAMENTO_TERRA:2.45:120.00x5:Experiente I@77.00:122.50,DESENVOLVIMENTO_BARRA:1.11:50.00x8:Avançado IV@82.92:52.50
                    resistencia=36.00 Praticante II@42.22:36.10
                    sabedoria=0/0/0 Iniciante IV@0.00
                    weeks=SLEEP:0/5 bal=2 streak=0,TRAINING:0/4 bal=0 streak=0,READING:0/5 bal=0 streak=0
                    rendimento=t1:110.00
                    maturity=SLEEP:16 EM_FORMACAO +14,TRAINING:0 NOVO +10,READING:0 NOVO +10
                    mood=CANSADO
                    suggestions=[Energia baixa: mire 8 h de sono nas próximas noites., Faltam 4 treinos para a meta; dias livres qui, sex, sáb, dom., Faltam 5 dias de leitura para a meta., Seu despertar variou 90 min em média; regularidade é o que mais pesa no sono.]
                    """, 8, """
                    rules=8
                    energia=0.00 BAIXA
                    fadiga=18.20 shown=false
                    estresse=33.33
                    saude=94.00
                    conditions=PRIVADO_DE_SONO/null
                    vigor=89.29 Avançado II@89.29
                    forca=Experiente I@79.96 LEVANTAMENTO_TERRA:2.45:120.00x5:Experiente I@77.00:122.50,DESENVOLVIMENTO_BARRA:1.11:50.00x8:Avançado IV@82.92:52.50
                    resistencia=36.00 Praticante II@42.22:36.10
                    sabedoria=0/0/0 Iniciante IV@0.00
                    weeks=SLEEP:0/5 bal=2 streak=0,TRAINING:0/4 bal=0 streak=0,READING:0/5 bal=0 streak=0
                    rendimento=t1:110.00
                    maturity=SLEEP:16 EM_FORMACAO +14,TRAINING:0 NOVO +10,READING:0 NOVO +10
                    mood=CANSADO
                    suggestions=[Energia baixa: mire 8 h de sono nas próximas noites., Faltam 4 treinos para a meta; dias livres qui, sex, sáb, dom., Faltam 5 dias de leitura para a meta., Seu despertar variou 90 min em média; regularidade é o que mais pesa no sono.]
                    questions=[]
                    """, 9, """
                    rules=9
                    energia=0.00 BAIXA
                    fadiga=18.20 shown=false
                    estresse=33.33
                    saude=97.00
                    conditions=PRIVADO_DE_SONO/null
                    vigor=89.29 Avançado II@89.29
                    forca=Experiente I@79.96 LEVANTAMENTO_TERRA:2.45:120.00x5:Experiente I@77.00:122.50,DESENVOLVIMENTO_BARRA:1.11:50.00x8:Avançado IV@82.92:52.50
                    resistencia=36.00 Praticante II@42.22:36.10
                    sabedoria=0/0/0 Iniciante IV@0.00
                    weeks=SLEEP:0/5 bal=3 streak=3,TRAINING:0/4 bal=0 streak=0,READING:0/5 bal=0 streak=0
                    rendimento=t1:110.00
                    maturity=SLEEP:17 EM_FORMACAO +13,TRAINING:0 NOVO +10,READING:0 NOVO +10
                    mood=CANSADO
                    suggestions=[Energia baixa: mire 8 h de sono nas próximas noites., Faltam 4 treinos para a meta; dias livres qui, sex, sáb., Faltam 5 dias de leitura para a meta., Seu despertar variou 90 min em média; regularidade é o que mais pesa no sono.]
                    questions=[]
                    """);

    private static LocalDate d(String date) {
        return LocalDate.parse(date);
    }

    private static CharacterInput facts() {
        LocalDate today = d("2026-12-10");
        List<SleepNight> nights = new ArrayList<>();
        for (int back = 1; back <= 28; back++) {
            LocalDate day = today.minusDays(back);
            int minutes = back % 5 == 0 ? 330 : 450 + (back % 3) * 15;
            String midpoint = back % 7 == 0 ? "05:30" : "03:" + (back % 2 == 0 ? "00" : "20");
            nights.add(NightFixtures.nightAround(day.toString(), midpoint, minutes));
        }
        List<WorkoutInput> sessions = List.of(
                new WorkoutInput(
                        "a",
                        d("2026-11-23"),
                        "Bulk",
                        60,
                        8,
                        List.of(
                                new SetInput(Exercise.SUPINO_RETO_BARRA, 20, 40, 4, 5),
                                new SetInput(Exercise.LEG_PRESS, 0, 180, 3, 10)),
                        d("2026-11-23").atTime(12, 0)),
                new WorkoutInput(
                        "b",
                        d("2026-11-30"),
                        "Bulk",
                        70,
                        7,
                        List.of(
                                new SetInput(Exercise.SUPINO_RETO_BARRA, 20, 50, 4, 5),
                                new SetInput(Exercise.AGACHAMENTO_LIVRE, 20, 80, 3, 5)),
                        d("2026-11-30").atTime(12, 0)),
                new WorkoutInput(
                        "c",
                        d("2026-12-08"),
                        "Bernal",
                        65,
                        9,
                        List.of(
                                new SetInput(Exercise.SUPINO_RETO_BARRA, 10, 60, 5, 3),
                                new SetInput(Exercise.PUXADA_FRONTAL, 0, 55, 4, 10)),
                        d("2026-12-08").atTime(12, 0)));
        Map<DayOfWeek, LocalTime> wake = Map.of(
                DayOfWeek.MONDAY, LocalTime.of(6, 0),
                DayOfWeek.TUESDAY, LocalTime.of(6, 0),
                DayOfWeek.WEDNESDAY, LocalTime.of(6, 0),
                DayOfWeek.THURSDAY, LocalTime.of(6, 0),
                DayOfWeek.FRIDAY, LocalTime.of(6, 0),
                DayOfWeek.SATURDAY, LocalTime.of(8, 0),
                DayOfWeek.SUNDAY, LocalTime.of(8, 0));
        return new CharacterInput(
                today,
                new ProfileInput(d("1980-05-10"), Sex.M),
                List.of(new SettingsInput(d("2026-11-01"), Instant.parse("2026-11-01T12:00:00Z"), 3, 5, wake)),
                nights,
                List.of(new LegacyNightInput(d("2026-10-20"), "fiz")),
                List.of(new CheckinInput(d("2026-12-10"), 4, 5, 5, 4), new CheckinInput(d("2026-12-09"), 3, 6, 4, 5)),
                List.of(new AnswerInput(
                        d("2026-12-06"),
                        ConditionCode.DOR_MUSCULAR,
                        com.lcs.daruma.training.model.MuscleGroup.PEITO,
                        true)),
                sessions,
                List.of(
                        new ReadingInput(
                                "r1", d("2026-12-07"), 1, 30, d("2026-12-07").atTime(12, 0)),
                        new ReadingInput(
                                "r2", d("2026-12-08"), 1, 45, d("2026-12-08").atTime(12, 0)),
                        new ReadingInput(
                                "r3", d("2026-12-09"), 2, 20, d("2026-12-09").atTime(12, 0))),
                List.of(
                        new BookInput(1, "Meditações", KnowledgeArea.FILOSOFIA, 300),
                        new BookInput(2, "Sapiens", KnowledgeArea.HISTORIA, 500)),
                List.of(new WeightInput(d("2026-11-01"), 82.5)),
                List.of(new Vo2Input(d("2026-11-10"), 44.2, "watch")),
                List.of(),
                Map.of(),
                AgendaInput.EMPTY,
                List.of(),
                LocalTime.NOON,
                List.of());
    }

    private static Map<DayOfWeek, LocalTime> wake(int hour) {
        Map<DayOfWeek, LocalTime> wake = new java.util.EnumMap<>(DayOfWeek.class);
        for (DayOfWeek day : DayOfWeek.values()) {
            wake.put(day, LocalTime.of(hour, 0));
        }
        return wake;
    }

    private static CharacterInput scenario(
            ProfileInput profile,
            List<SleepNight> nights,
            List<CheckinInput> checkins,
            List<WorkoutInput> sessions,
            List<Vo2Input> vo2) {
        return new CharacterInput(
                d("2026-12-10"),
                profile,
                List.of(new SettingsInput(d("2026-11-01"), Instant.parse("2026-11-01T12:00:00Z"), 4, 5, wake(7))),
                nights,
                List.of(),
                checkins,
                List.of(),
                sessions,
                List.of(),
                List.of(),
                List.of(new WeightInput(d("2026-11-01"), 64)),
                vo2,
                List.of(),
                Map.of(),
                AgendaInput.EMPTY,
                List.of(),
                LocalTime.NOON,
                List.of());
    }

    /**
     * A 27-year-old woman who sleeps 7 h 30 min at a steady midpoint and trains every day for two weeks (fatigue on 10 of the last 14 days from 70.6 up, the 11th at 66.6), on all
     * four ruler lifts: the female strength ruler, the 20-29 VO2max band, Sobrecarregado and Descansado.
     */
    private static CharacterInput female() {
        List<SleepNight> nights = new ArrayList<>();
        for (int back = 1; back <= 28; back++) {
            nights.add(NightFixtures.nightAround(d("2026-12-10").minusDays(back).toString(), "03:00", 450));
        }
        List<WorkoutInput> sessions = new ArrayList<>();
        for (int back = 1; back <= 14; back++) {
            LocalDate day = d("2026-12-10").minusDays(back);
            sessions.add(new WorkoutInput(
                    "f" + back,
                    day,
                    "Bulk",
                    60,
                    6,
                    List.of(
                            new SetInput(Exercise.AGACHAMENTO_LIVRE, 20, 30 + back, 4, 5),
                            new SetInput(Exercise.SUPINO_RETO_BARRA, 20, 10 + back, 4, 5),
                            new SetInput(Exercise.LEVANTAMENTO_TERRA, 20, 40 + back, 3, 5),
                            new SetInput(Exercise.DESENVOLVIMENTO_BARRA, 20, back, 3, 8)),
                    day.atTime(12, 0)));
        }
        return scenario(
                new ProfileInput(d("1999-03-02"), Sex.F),
                nights,
                List.of(new CheckinInput(d("2026-12-10"), 4, 6, 6, 3), new CheckinInput(d("2026-12-09"), 4, 7, 7, 3)),
                sessions,
                List.of(new Vo2Input(d("2026-11-20"), 38.0, "cooper")));
    }

    /**
     * A 52-year-old man with five hours of sleep for the last six nights after weeks of good ones, and one light
     * session: Privado de sono, the 50-59 VO2max band and the male ruler on the lifts the first scenario never loads.
     */
    private static CharacterInput tired() {
        List<SleepNight> nights = new ArrayList<>();
        for (int back = 1; back <= 28; back++) {
            nights.add(NightFixtures.nightAround(
                    d("2026-12-10").minusDays(back).toString(), "03:00", back <= 6 ? 300 : 480));
        }
        List<WorkoutInput> sessions = List.of(new WorkoutInput(
                "t1",
                d("2026-12-03"),
                "Bulk",
                50,
                5,
                List.of(
                        new SetInput(Exercise.LEVANTAMENTO_TERRA, 20, 100, 3, 5),
                        new SetInput(Exercise.DESENVOLVIMENTO_BARRA, 20, 30, 3, 8)),
                d("2026-12-03").atTime(12, 0)));
        return scenario(
                new ProfileInput(d("1974-02-02"), Sex.M),
                nights,
                List.of(new CheckinInput(d("2026-12-10"), 2, 3, 3, 2)),
                sessions,
                List.of(new Vo2Input(d("2026-11-20"), 36.0, "cooper")));
    }

    static String summary(CharacterState state) {
        return String.join(
                "\n",
                "rules=" + state.rulesVersion(),
                "energia=" + number(state.status().energia().value().orElse(-1)) + " "
                        + state.status().energia().band(),
                "fadiga=" + number(state.status().fadiga()) + " shown="
                        + state.status().fadigaShown(),
                "estresse=" + number(state.status().estresse().orElse(-1)),
                "saude=" + number(state.weeks().saude()),
                "conditions="
                        + state.conditions().stream()
                                .map(c -> c.code() + "/" + c.muscleGroup())
                                .collect(Collectors.joining(",")),
                "vigor=" + number(state.vigor().value().orElse(-1)) + " "
                        + at(state.vigor().level()),
                "forca=" + at(state.forca().level()) + " "
                        + state.forca().lifts().stream()
                                .map(l -> l.exercise() + ":"
                                        + (l.ratio().isPresent()
                                                ? number(l.ratio().getAsDouble())
                                                : "-")
                                        + ":"
                                        + l.source()
                                                .map(set -> number(set.kg()) + "x" + set.reps())
                                                .orElse("-")
                                        + ":" + at(l.level()) + ":"
                                        + number(l.nextKg().orElse(-1)))
                                .collect(Collectors.joining(",")),
                "resistencia=" + number(state.resistencia().vo2max().orElse(-1)) + " "
                        + at(state.resistencia().level()) + ":"
                        + number(state.resistencia().nextVo2max().orElse(-1)),
                "sabedoria=" + state.sabedoria().totalPages() + "/"
                        + state.sabedoria().pagesYear() + "/"
                        + state.sabedoria().booksFinished() + " "
                        + at(Optional.of(state.sabedoria().level())),
                "weeks="
                        + java.util.Arrays.stream(Habit.values())
                                .map(h -> h + ":"
                                        + state.weeks()
                                                .week(h, WeekEngine.weekStartOf(d("2026-12-10"), Rules.CURRENT))
                                                .count()
                                        + "/"
                                        + state.weeks()
                                                .week(h, WeekEngine.weekStartOf(d("2026-12-10"), Rules.CURRENT))
                                                .target()
                                        + " bal=" + state.weeks().balance(h) + " streak="
                                        + state.weeks().streak(h))
                                .collect(Collectors.joining(",")),
                "rendimento="
                        + state.rendimentoBySession().entrySet().stream()
                                .sorted(Map.Entry.comparingByKey())
                                .map(e -> e.getKey() + ":" + number(e.getValue() * 100))
                                .collect(Collectors.joining(",")),
                "maturity="
                        + state.maturity().stream()
                                .map(m -> m.habit() + ":" + m.score() + " " + m.stage() + " +" + m.pointsToNext())
                                .collect(Collectors.joining(",")),
                "mood=" + state.mood(),
                "suggestions=" + state.suggestions(),
                "questions=" + state.questions());
    }

    private static String at(Optional<Level> level) {
        return level.map(l -> l.name() + "@" + number(l.position())).orElse("-");
    }

    private static String number(double value) {
        return String.format(java.util.Locale.ROOT, "%.2f", value);
    }

    @Test
    void goldenValuesUnderRulesV9() {
        Map<String, Map<Integer, String>> goldens =
                Map.of("male", GOLDEN_MALE, "female", GOLDEN_FEMALE, "tired", GOLDEN_TIRED);
        Map<String, CharacterInput> scenarios = Map.of("male", facts(), "female", female(), "tired", tired());

        assertThat(Rules.CURRENT.questions())
                .as("the daily questions open at 18:00 and a book is in progress for 14 days")
                .isEqualTo(new Rules.Questions(LocalTime.of(18, 0), 14));
        scenarios.forEach((name, input) -> {
            String expected = goldens.get(name).get(Rules.CURRENT.version());

            assertThat(expected)
                    .as("a golden entry for rules version %d, scenario %s", Rules.CURRENT.version(), name)
                    .isNotNull();
            assertThat(summary(CharacterEngine.compute(input, Rules.CURRENT)))
                    .as("scenario %s", name)
                    .isEqualTo(expected.stripTrailing());
        });
    }
}
