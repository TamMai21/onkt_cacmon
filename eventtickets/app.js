const env = require("./config/env");
const express = require("express");
const path = require("path");
const ticketRoutes = require("./routes/ticketRoutes");

const app = express();

// View engine
app.set("view engine", "ejs");
app.set("views", path.join(__dirname, "views"));

// Middleware
app.use(express.urlencoded({ extended: true }));
app.use(express.json());
app.use(express.static("public"));

// Routes
app.use("/", ticketRoutes);

// Error handler
app.use((err, req, res, next) => {
    console.error(err);
    res.status(500).render("error", { message: "Lỗi server: " + err.message });
});

const PORT = env.PORT || 3000;
app.listen(PORT, () => {
    console.log(`Server running at http://localhost:${PORT}`);
});
