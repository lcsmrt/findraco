import { useEffect, useState } from "react";

/**
 * Leaves the single-page app for a page the server serves (an authorization request, an app's home):
 * a full page load. Answers where the browser is going, so the page can say so while it loads.
 */
export function useLeaveTo(): [string | undefined, (url: string) => void] {
  const [destination, setDestination] = useState<string>();

  useEffect(() => {
    if (destination) window.location.assign(destination);
  }, [destination]);

  return [destination, setDestination];
}
