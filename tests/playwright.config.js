import { defineConfig } from "@playwright/test";

const mvnw = process.platform === "win32" ? ".\\mvnw.cmd" : "./mvnw";

export default defineConfig({
  testDir: "./e2e",
  // Safe because every test uses its own data.
  fullyParallel: true,
  workers: 2,
  reporter: [["list"], ["html", { open: "never" }]],
  use: {
    baseURL: "http://localhost:8080",
    // Uses the Chrome already installed, so no extra browser download is needed.
    channel: "chrome",
    // Keep evidence only when something fails.
    screenshot: "only-on-failure",
    trace: "retain-on-failure",
  },
  // Starts both apps if they are not running yet, and stops them afterwards. MySQL must be running.
  webServer: [
    {
      command: `${mvnw} -B -q spring-boot:run`,
      cwd: "../backend",
      url: "http://localhost:8085/api/surveys",
      reuseExistingServer: true,
      timeout: 180_000,
    },
    {
      command: "npm run serve",
      cwd: "../frontend",
      url: "http://localhost:8080",
      reuseExistingServer: true,
      timeout: 180_000,
    },
  ],
});
