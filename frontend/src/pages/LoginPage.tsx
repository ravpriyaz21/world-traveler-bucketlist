import React, { useState } from "react";
import api from "../api";
import { useNavigate } from "react-router-dom";

type Mode = "login" | "register";

const LoginPage: React.FC = () => {
  const [mode, setMode] = useState<Mode>("login");
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [homeCountry, setHomeCountry] = useState("SG");
  const [themeColor, setThemeColor] = useState("#00E5FF");
  const [error, setError] = useState<string | null>(null);
  const navigate = useNavigate();

  const submit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    try {
      if (mode === "login") {
        const res = await api.post("/auth/login", { username, password });
        localStorage.setItem("jwt", res.data.token);
        localStorage.setItem("user", JSON.stringify(res.data.user));
      } else {
        const res = await api.post("/auth/register", {
          username,
          password,
          homeCountry,
          themeColor
        });
        localStorage.setItem("jwt", res.data.token);
        localStorage.setItem("user", JSON.stringify(res.data.user));
      }
      navigate("/app");
    } catch (err: any) {
      setError(err?.response?.data?.error || "Something went wrong");
    }
  };

  return (
    <div className="auth-container">
      <div className="auth-card">
        <h1>World Traveler Bucket List</h1>
        <div className="toggle">
          <button
            className={mode === "login" ? "active" : ""}
            onClick={() => setMode("login")}
          >
            Login
          </button>
          <button
            className={mode === "register" ? "active" : ""}
            onClick={() => setMode("register")}
          >
            Register
          </button>
        </div>
        <form onSubmit={submit} className="auth-form">
          <input
            placeholder="Username"
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            required
            minLength={3}
          />
          <input
            type="password"
            placeholder="Password (min 8 chars)"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
            minLength={8}
          />
          {mode === "register" && (
            <>
              <input
                placeholder="Home Country (e.g. SG)"
                value={homeCountry}
                onChange={(e) => setHomeCountry(e.target.value.toUpperCase())}
                maxLength={2}
              />
              <input
                type="color"
                value={themeColor}
                onChange={(e) => setThemeColor(e.target.value)}
              />
            </>
          )}
          {error && <div className="error">{error}</div>}
          <button type="submit" className="primary">
            {mode === "login" ? "Login" : "Register"}
          </button>
        </form>
      </div>
    </div>
  );
};

export default LoginPage;