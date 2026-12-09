import { useLocation } from "react-router-dom";

/** Where a page under test navigated to, as text a test can read. */
export function CurrentPath() {
  const location = useLocation();
  return <output aria-label="navigated to">{`${location.pathname}${location.search}`}</output>;
}
