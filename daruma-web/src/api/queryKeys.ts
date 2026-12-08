/** Every read of the player's character hangs under one key, so a record refreshes all the screens at once. */
export const DARUMA_KEY = ["daruma"] as const;

export const HOME_KEY = [...DARUMA_KEY, "home"] as const;
export const SHEET_KEY = [...DARUMA_KEY, "sheet"] as const;
export const REGISTER_KEY = [...DARUMA_KEY, "register"] as const;
export const TRAINING_KEY = [...DARUMA_KEY, "training"] as const;
export const WEEK_KEY = [...DARUMA_KEY, "week"] as const;
export const PROFILE_KEY = [...DARUMA_KEY, "profile"] as const;
