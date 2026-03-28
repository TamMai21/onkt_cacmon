const express = require("express");
const router = express.Router();
const upload = require("../middlewares/upload");
const controller = require("../controllers/ticketController");

// Pages
router.get("/", controller.getAllTickets);
router.get("/add", controller.showAddForm);
router.get("/edit/:id", controller.showEditForm);

// Actions
router.post("/add", upload.single("image"), controller.createTicket);
router.post("/edit/:id", upload.single("image"), controller.updateTicket);
router.post("/delete/:id", controller.deleteTicket);

// Search & Filter
router.get("/search", controller.searchTickets);
router.get("/filter", controller.filterByStatus);

// API
router.get("/api/ticket/:id", controller.getTicketDetails);

module.exports = router;
