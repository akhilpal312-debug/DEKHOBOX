// Local development server. Vercel does not use this file.
import app from "./app.js";

const PORT = Number(process.env.PORT || 7000);
const HOST = process.env.HOST || "0.0.0.0";

app.listen(PORT, HOST, () => {
  console.log(`Movebox metadata add-on listening on http://${HOST}:${PORT}`);
});
