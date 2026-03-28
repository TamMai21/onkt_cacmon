const { v4: uuidv4 } = require("uuid");
const ticketModel = require("../models/ticketModel");
const { uploadToS3 } = require("../utils/s3Upload");
const { validateTicket, calculateDiscount, calculateTotalAmount, getTicketStatus } = require("../utils/validation");

// Get all tickets
exports.getAllTickets = async (req, res) => {
    try {
        const tickets = await ticketModel.getAllTickets();
        res.render("index", { tickets, message: null });
    } catch (err) {
        console.log('Error:', err);
        res.render("index", { tickets: [], message: "Lỗi khi lấy dữ liệu" });
    }
};

// Show add form
exports.showAddForm = (req, res) => {
    res.render("add", { errors: [], oldData: {} });
};

// Add ticket
exports.createTicket = async (req, res) => {
    try {
        const errors = validateTicket(req.body);

        if (errors.length > 0) {
            return res.render("add", { errors, oldData: req.body });
        }

        // Check if ticket ID already exists
        const existingTicket = await ticketModel.getTicketById(req.body.ticketId);
        if (existingTicket) {
            errors.push("Mã vé này đã tồn tại");
            return res.render("add", { errors, oldData: req.body });
        }

        let imageUrl = "";
        if (req.file) {
            imageUrl = await uploadToS3(req.file);
            if (!imageUrl) {
                errors.push("Lỗi upload ảnh lên S3");
                return res.render("add", { errors, oldData: req.body });
            }
        }

        const ticket = {
            id: req.body.ticketId,
            eventName: req.body.eventName,
            holderName: req.body.holderName,
            category: req.body.category,
            quantity: Number(req.body.quantity),
            pricePerTicket: Number(req.body.pricePerTicket),
            status: req.body.status,
            imageUrl: imageUrl,
            createdAt: new Date().toISOString()
        };

        await ticketModel.createTicket(ticket);
        res.redirect("/");
    } catch (err) {
        console.error(err);
        res.render("add", { errors: ["Lỗi: " + err.message], oldData: req.body });
    }
};

// Show edit form
exports.showEditForm = async (req, res) => {
    try {
        const ticket = await ticketModel.getTicketById(req.params.id);
        if (!ticket) {
            return res.status(404).render("error", { message: "Vé không tồn tại" });
        }
        res.render("edit", { ticket, errors: [] });
    } catch (err) {
        console.error(err);
        res.status(500).render("error", { message: "Lỗi: " + err.message });
    }
};

// Update ticket
exports.updateTicket = async (req, res) => {
    try {
        const errors = validateTicket(req.body);

        if (errors.length > 0) {
            const ticket = await ticketModel.getTicketById(req.params.id);
            return res.render("edit", { ticket, errors });
        }

        const ticket = await ticketModel.getTicketById(req.params.id);

        let imageUrl = ticket.imageUrl || "";
        if (req.file) {
            imageUrl = await uploadToS3(req.file);
            if (!imageUrl) {
                errors.push("Lỗi upload ảnh lên S3");
                return res.render("edit", { ticket, errors });
            }
        }

        const updateData = {
            eventName: req.body.eventName,
            holderName: req.body.holderName,
            category: req.body.category,
            quantity: Number(req.body.quantity),
            pricePerTicket: Number(req.body.pricePerTicket),
            status: req.body.status,
            imageUrl: imageUrl
        };

        await ticketModel.updateTicket(req.params.id, updateData);
        res.redirect("/");
    } catch (err) {
        console.error(err);
        const ticket = await ticketModel.getTicketById(req.params.id);
        res.render("edit", { ticket, errors: ["Lỗi: " + err.message] });
    }
};

// Delete ticket
exports.deleteTicket = async (req, res) => {
    try {
        await ticketModel.deleteTicket(req.params.id);
        res.redirect("/");
    } catch (err) {
        console.error(err);
        res.status(500).json({ message: "Lỗi khi xóa vé" });
    }
};

// Search tickets
exports.searchTickets = async (req, res) => {
    try {
        const keyword = req.query.q || "";
        const tickets = keyword ? await ticketModel.searchTickets(keyword) : await ticketModel.getAllTickets();
        res.render("index", { tickets, message: null });
    } catch (err) {
        console.error(err);
        res.render("index", { tickets: [], message: "Lỗi khi tìm kiếm" });
    }
};

// Filter by status
exports.filterByStatus = async (req, res) => {
    try {
        const status = req.query.status;
        const tickets = await ticketModel.filterByStatus(status);
        res.render("index", { tickets, message: null });
    } catch (err) {
        console.error(err);
        res.render("index", { tickets: [], message: "Lỗi khi lọc dữ liệu" });
    }
};

// Get ticket details
exports.getTicketDetails = async (req, res) => {
    try {
        const ticket = await ticketModel.getTicketById(req.params.id);
        if (!ticket) {
            return res.status(404).render("error", { message: "Vé không tồn tại" });
        }
        res.render("detail", { ticket });
    } catch (err) {
        console.error(err);
        res.status(500).render("error", { message: "Lỗi: " + err.message });
    }
};
