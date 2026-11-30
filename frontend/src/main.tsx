import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { BrowserRouter } from "react-router";
import App from "./App";
import { DataProvider } from "./context/DataProvider";
import { PokedexProvider } from "./context/PokedexProvider";
import { ToastProvider } from "./context/ToastProvider";
import "./index.css";

createRoot(document.getElementById("root")!).render(
  <StrictMode>
    <BrowserRouter>
      <PokedexProvider>
        <ToastProvider>
          <DataProvider>
            <App />
          </DataProvider>
        </ToastProvider>
      </PokedexProvider>
    </BrowserRouter>
  </StrictMode>,
);
