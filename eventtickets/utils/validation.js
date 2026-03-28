function validateTicket(data) {
    const errors = [];

    if (!data.ticketId || data.ticketId.trim() === "") {
        errors.push("Mã vé không được rỗng");
    }

    if (!data.eventName || data.eventName.trim().length < 3) {
        errors.push("Tên sự kiện phải có ít nhất 3 ký tự");
    }

    if (!data.holderName || data.holderName.trim().length < 2) {
        errors.push("Tên chủ sự kiện phải có ít nhất 2 ký tự");
    }

    if (!data.category || !["Standard", "VIP", "VVIP"].includes(data.category)) {
        errors.push("Loại vé phải là: Standard, VIP hoặc VVIP");
    }

    if (isNaN(data.pricePerTicket) || Number(data.pricePerTicket) <= 0) {
        errors.push("Giá vé phải > 0");
    }

    if (isNaN(data.quantity) || Number(data.quantity) < 0) {
        errors.push("Số lượng phải >= 0");
    }

    if (!data.status || !["Upcoming", "Sold", "Cancelled"].includes(data.status)) {
        errors.push("Trạng thái phải là: Upcoming, Sold hoặc Cancelled");
    }

    return errors;
}

function calculateDiscount(category, quantity) {
    if (category === "VIP" && quantity >= 4) return 0.10;
    if (category === "VVIP" && quantity >= 2) return 0.15;
    return 0;
}

function calculateTotalAmount(pricePerTicket, quantity) {
    return Number(pricePerTicket) * Number(quantity);
}

function getTicketStatus(quantity) {
    if (quantity <= 0) return "Hết vé";
    if (quantity <= 10) return "Sắp hết";
    return "Còn vé";
}

module.exports = {
    validateTicket,
    calculateDiscount,
    calculateTotalAmount,
    getTicketStatus
};
