import React from "react";
import { ComposableMap, Geographies, Geography } from "react-simple-maps";

/**
 * Offline map source served by Spring Boot static resources:
 * http://localhost:8080/countries.geojson
 */
const geoUrl = "/countries.geojson";

export type PinStatus = "WANT" | "VISITED";

export type CountryPinInfo = {
  status: PinStatus;
};

interface WorldMapProps {
  pinsByCountry: Record<string, CountryPinInfo | undefined>;
  heatmapCounts: Record<string, number>;
  heatmapOn: boolean;
  userColor: string;
  onCountryClick: (countryCode: string) => void;
}

const WorldMap: React.FC<WorldMapProps> = ({
  pinsByCountry,
  heatmapCounts,
  heatmapOn,
  userColor,
  onCountryClick
}) => {
  const maxCount =
    Object.values(heatmapCounts).length > 0
      ? Math.max(...Object.values(heatmapCounts))
      : 0;

  const normalizeIso2 = (value: unknown): string | null => {
    if (typeof value !== "string") return null;
    const iso = value.trim().toUpperCase();
    if (!iso || iso === "-99" || iso.length !== 2) return null;
    return iso;
  };

  const getCountryName = (props: any): string => {
    return (
      props?.NAME ||
      props?.ADMIN ||
      props?.name ||
      props?.NAME_EN ||
      props?.FORMAL_EN ||
      "Unknown"
    );
  };

  const getFill = (iso2: string | null) => {
    // Never crash or render "invisible white"
    if (!iso2) return "#6b7aa6"; // richer blue-gray baseline

    if (heatmapOn) {
      const count = heatmapCounts[iso2] || 0;
      if (count === 0 || maxCount === 0) return "#8d99ae";

      const intensity = count / maxCount;
      const r = 255;
      const g = Math.round(200 - 150 * intensity);
      const b = Math.round(255 - 200 * intensity);
      return `rgb(${r},${g},${b})`;
    }

    const pin = pinsByCountry[iso2];
    if (!pin) return "#cbd5e1"; // light steel (visible on white)

    if (pin.status === "VISITED") return "#00f5d4"; // neon teal
    return userColor || "#ff9800";
  };

  return (
    <div className="map-wrapper">
      <ComposableMap projectionConfig={{ scale: 150 }}>
        <Geographies geography={geoUrl}>
          {({ geographies }) =>
            geographies.map((geo) => {
              const props: any = geo.properties || {};

              const iso2 =
                normalizeIso2(props.ISO_A2) ||
                normalizeIso2(props.iso_a2) ||
                normalizeIso2(props.ISO2) ||
                normalizeIso2(props["ISO3166-1-Alpha-2"]);

              const name = getCountryName(props);

              return (
                <Geography
                  key={geo.rsmKey}
                  geography={geo}
                  onClick={() => {
                    if (iso2) onCountryClick(iso2);
                  }}
                  stroke="#1f2a44"
                  strokeWidth={0.4}
                  style={{
                    default: {
                      fill: getFill(iso2),
                      outline: "none"
                    },
                    hover: {
                      // fill: "#ffd166", // warm yellow hover
					  fill: "#ff3df2", // warm yellow hover
                      outline: "none",
                      cursor: iso2 ? "pointer" : "default"
                    },
                    pressed: {
                      fill: "#f77f00", // strong orange pressed
                      outline: "none"
                    }
                  }}
                  title={iso2 ? `${name} (${iso2})` : name}
                />
              );
            })
          }
        </Geographies>
      </ComposableMap>
    </div> 
  );
};

export default WorldMap;