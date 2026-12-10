import { useCallback, useState } from "react";
import { TEAM } from "@/data/team";

/** The chosen developer. Counts on past the last one to the first. */
export function useDeveloper() {
  const [selected, setSelected] = useState(0);
  const select = useCallback(
    (index: number) => setSelected((index + TEAM.length) % TEAM.length),
    []
  );
  return { selected, select };
}
