import "axios";

declare module "axios" {
  interface AxiosRequestConfig {
    /** Set on the one retry a 403 earns, so a second 403 is final. */
    csrfRetried?: boolean;
  }
}
