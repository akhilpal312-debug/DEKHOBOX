// Vercel entrypoint (zero-config Express).
//
// Vercel looks for app.js / index.js / server.js at the project root (or in src/)
// and requires the Express app as the default export. This file only re-exports
// the app, so the same code runs locally and as a Vercel Function.
import app from "./server/app.js";

export default app;
