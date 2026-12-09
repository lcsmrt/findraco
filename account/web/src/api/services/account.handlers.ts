import { http, HttpResponse } from "msw";
import type { ClientResponse, ProblemType, SessionResponse, SignInResponse, User } from "../dtos";

const API = "*/api/account";

export const CSRF_TOKEN = "csrf-token-of-the-session";

export const aUser: User = { id: 7, email: "ana@example.com", name: "Ana" };

export const daruma: ClientResponse = {
  name: "Daruma",
  redirectHost: "daruma.lcsmrt.com",
  homeUri: "https://daruma.lcsmrt.com/",
};

export function problem(status: number, slug: ProblemType) {
  return HttpResponse.json(
    { type: `urn:account:problem:${slug}`, status, title: "Error", detail: slug },
    { status, headers: { "Content-Type": "application/problem+json" } },
  );
}

export function sessionHandler(user: User | null = null) {
  return http.get(`${API}/session`, () =>
    HttpResponse.json<SessionResponse>({ csrfToken: CSRF_TOKEN, user }),
  );
}

export function clientHandler(client: ClientResponse = daruma) {
  return http.get(`${API}/client`, () => HttpResponse.json(client));
}

export function unknownClientHandler() {
  return http.get(`${API}/client`, () => problem(404, "not-found"));
}

export function signInHandler(answer: SignInResponse = { next: null }) {
  return http.post(`${API}/sign-in`, () => HttpResponse.json(answer));
}

export function signInFailsHandler(slug: ProblemType = "invalid-credentials", status = 401) {
  return http.post(`${API}/sign-in`, () => problem(status, slug));
}

export function signUpHandler(answer: SignInResponse = { next: null }) {
  return http.post(`${API}/sign-up`, () => HttpResponse.json(answer, { status: 201 }));
}

export function forgotPasswordHandler() {
  return http.post(`${API}/forgot-password`, () => new HttpResponse(null, { status: 204 }));
}

export function validateResetTokenHandler(valid = true) {
  return http.get(`${API}/reset-password/validate`, () => HttpResponse.json({ valid }));
}

export function resetPasswordHandler() {
  return http.post(`${API}/reset-password`, () => new HttpResponse(null, { status: 204 }));
}

export function changePasswordHandler() {
  return http.post(`${API}/password`, () => new HttpResponse(null, { status: 204 }));
}

export function changePasswordFailsHandler(slug: ProblemType = "current-password-wrong") {
  return http.post(`${API}/password`, () => problem(422, slug));
}

export function signOutHandler() {
  return http.post(`${API}/sign-out`, () => new HttpResponse(null, { status: 204 }));
}
