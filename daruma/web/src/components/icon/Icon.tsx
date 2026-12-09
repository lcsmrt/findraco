import { ICONS, ICON_GRID, type IconName } from "./icons";

type IconProps = {
  name: IconName;
  /** 16 or 24 px: sizes where the 8 by 8 grid lands on whole pixels. */
  size?: 16 | 24;
  /** Its accessible name. Left out, the icon is decoration and hidden from assistive technology. */
  label?: string;
};

const SIZE_CLASS = { 16: "size-4", 24: "size-6" } as const;

/** A pixel icon in the colour of the text around it. */
export function Icon({ name, size = 16, label }: IconProps) {
  return (
    <svg
      viewBox={`0 0 ${ICON_GRID} ${ICON_GRID}`}
      shapeRendering="crispEdges"
      fill="currentColor"
      className={`${SIZE_CLASS[size]} shrink-0`}
      role={label ? "img" : undefined}
      aria-label={label}
      aria-hidden={label ? undefined : true}
    >
      {ICONS[name].map(([x, y, width, height]) => (
        <rect key={`${x}-${y}`} x={x} y={y} width={width} height={height} />
      ))}
    </svg>
  );
}
