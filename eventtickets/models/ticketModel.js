const { docClient } = require("../config/aws");
const {
    PutCommand,
    GetCommand,
    ScanCommand,
    UpdateCommand,
    DeleteCommand
} = require("@aws-sdk/lib-dynamodb");
const env = require("../config/env");

const TABLE_NAME = env.DYNAMODB_TABLE;

// Create/Add ticket
async function createTicket(ticket) {
    const params = {
        TableName: TABLE_NAME,
        Item: ticket
    };
    await docClient.send(new PutCommand(params));
}

// Get all tickets
async function getAllTickets() {
    const params = { TableName: TABLE_NAME };
    const result = await docClient.send(new ScanCommand(params));
    return result.Items || [];
}

// Get ticket by ID
async function getTicketById(ticketId) {
    const params = {
        TableName: TABLE_NAME,
        Key: { id: ticketId }
    };
    const result = await docClient.send(new GetCommand(params));
    return result.Item || null;
}

// Search tickets by name
async function searchTickets(keyword) {
    const params = {
        TableName: TABLE_NAME,
        FilterExpression: "contains(eventName, :kw)",
        ExpressionAttributeValues: {
            ":kw": keyword
        }
    };
    const result = await docClient.send(new ScanCommand(params));
    return result.Items || [];
}

// Filter by status
async function filterByStatus(status) {
    const params = {
        TableName: TABLE_NAME,
        FilterExpression: "#status = :status",
        ExpressionAttributeNames: {
            "#status": "status"
        },
        ExpressionAttributeValues: {
            ":status": status
        }
    };
    const result = await docClient.send(new ScanCommand(params));
    return result.Items || [];
}

// Update ticket
async function updateTicket(ticketId, data) {
    const params = {
        TableName: TABLE_NAME,
        Key: { id: ticketId },
        UpdateExpression: `
      SET eventName = :eventName,
          holderName = :holderName,
          category = :category,
          quantity = :quantity,
          pricePerTicket = :pricePerTicket,
          #status = :status,
          imageUrl = :imageUrl,
          updatedAt = :updatedAt
    `,
        ExpressionAttributeNames: {
            "#status": "status"
        },
        ExpressionAttributeValues: {
            ":eventName": data.eventName,
            ":holderName": data.holderName,
            ":category": data.category,
            ":quantity": Number(data.quantity),
            ":pricePerTicket": Number(data.pricePerTicket),
            ":status": data.status,
            ":imageUrl": data.imageUrl || "",
            ":updatedAt": new Date().toISOString()
        }
    };
    await docClient.send(new UpdateCommand(params));
}

// Delete ticket
async function deleteTicket(ticketId) {
    const params = {
        TableName: TABLE_NAME,
        Key: { id: ticketId }
    };
    await docClient.send(new DeleteCommand(params));
}

module.exports = {
    createTicket,
    getAllTickets,
    getTicketById,
    searchTickets,
    filterByStatus,
    updateTicket,
    deleteTicket
};
