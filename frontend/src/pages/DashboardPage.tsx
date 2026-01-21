import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../api";
import WorldMap, { CountryPinInfo, PinStatus } from "../components/WorldMap";
import PinModal, { PinFormValues, Priority } from "../components/PinModal";

interface User {
  id: number;
  username: string;
  homeCountry?: string;
  themeColor?: string;
}

interface Pin {
  id: number;
  countryCode: string;
  status: PinStatus;
  priority: Priority;
  notes: string;
}

const DashboardPage: React.FC = () => {
  const navigate = useNavigate();
  const [user, setUser] = useState<User | null>(
    localStorage.getItem("user")
      ? JSON.parse(localStorage.getItem("user") as string)
      : null
  );
  const [pins, setPins] = useState<Pin[]>([]);
  const [modalOpen, setModalOpen] = useState(false);
  const [modalEdit, setModalEdit] = useState(false);
  const [modalPinId, setModalPinId] = useState<number | null>(null);
  const [modalInitial, setModalInitial] = useState<PinFormValues>({
    countryCode: "",
    status: "WANT",
    priority: "MEDIUM",
    notes: ""
  });

  // Heatmap disabled (keeping WorldMap props stable without refactor)
  const heatmapOn = false;
  const heatmapCounts: Record<string, number> = {};

  const logout = () => {
    localStorage.removeItem("jwt");
    localStorage.removeItem("user");
    navigate("/login");
  };

  const loadUser = async () => {
    const res = await api.get("/me");
    setUser(res.data);
    localStorage.setItem("user", JSON.stringify(res.data));
  };

  const loadPins = async () => {
    const res = await api.get("/pins");
    setPins(res.data);
  };

  useEffect(() => {
    loadUser().catch(() => logout());
    loadPins().catch(() => logout());
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const pinsByCountry: Record<string, CountryPinInfo> = {};
  pins.forEach((p) => {
    pinsByCountry[p.countryCode.toUpperCase()] = { status: p.status };
  });

  const onCountryClick = (countryCode: string) => {
    const upper = countryCode.toUpperCase();
    const existing = pins.find((p) => p.countryCode.toUpperCase() === upper);

    if (existing) {
      setModalEdit(true);
      setModalPinId(existing.id);
      setModalInitial({
        countryCode: existing.countryCode,
        status: existing.status,
        priority: existing.priority,
        notes: existing.notes
      });
    } else {
      setModalEdit(false);
      setModalPinId(null);
      setModalInitial({
        countryCode: upper,
        status: "WANT",
        priority: "MEDIUM",
        notes: ""
      });
    }

    setModalOpen(true);
  };

  const handleSave = async (values: PinFormValues) => {
    if (modalEdit && modalPinId != null) {
      await api.put(`/pins/${modalPinId}`, {
        status: values.status,
        priority: values.priority,
        notes: values.notes
      });
    } else {
      await api.post("/pins", values);
    }

    setModalOpen(false);
    await loadPins();
  };

  const deletePin = async (id: number) => {
    await api.delete(`/pins/${id}`);
    await loadPins();
  };

  const themeColor = user?.themeColor || "#00E5FF";

  return (
    <div className="dashboard">
      <header className="header" style={{ borderBottomColor: themeColor }}>
        <div className="logo">🌍 World Traveler</div>
        <div className="header-right">
          <span className="username-badge">
            Logged in as <strong>{user?.username}</strong>
          </span>
          <button onClick={logout}>Logout</button>
        </div>
      </header>

      <div className="content">
        <div className="left-panel">
          <WorldMap
            pinsByCountry={pinsByCountry}
            heatmapCounts={heatmapCounts}
            heatmapOn={heatmapOn}
            userColor={themeColor}
            onCountryClick={onCountryClick}
          />
          {/* Global heatmap toggle removed (kept app simpler for DevOps learning) */}
        </div>

        <div className="right-panel">
          <h2>My Bucket List</h2>
          <div className="pins-list">
            {pins.map((p) => (
              <div
                key={p.id}
                className={`pin-card ${p.status === "VISITED" ? "visited" : "want"}`}
              >
                <div className="pin-header">
                  <span className="country-code">{p.countryCode}</span>
                  <span className={`badge status-${p.status.toLowerCase()}`}>
                    {p.status}
                  </span>
                  <span className={`badge priority-${p.priority.toLowerCase()}`}>
                    {p.priority}
                  </span>
                </div>

                <div className="pin-notes">{p.notes || "No notes yet"}</div>

                <div className="pin-actions">
                  <button onClick={() => onCountryClick(p.countryCode)}>Edit</button>
                  <button onClick={() => deletePin(p.id)}>Delete</button>
                </div>
              </div>
            ))}

            {pins.length === 0 && (
              <div className="empty">
                Click any country on the map to start your bucket list!
              </div>
            )}
          </div>
        </div>
      </div>

      <PinModal
        open={modalOpen}
        isEdit={modalEdit}
        initial={modalInitial}
        onClose={() => setModalOpen(false)}
        onSave={handleSave}
      />
    </div>
  );
};

export default DashboardPage;