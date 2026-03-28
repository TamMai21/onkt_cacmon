const { s3Client } = require("../config/aws");
const { PutObjectCommand } = require("@aws-sdk/client-s3");
const env = require("../config/env");

async function uploadToS3(file) {
    if (!file) return null;

    const fileName = Date.now() + "-" + file.originalname;

    const command = new PutObjectCommand({
        Bucket: env.S3_BUCKET_NAME,
        Key: fileName,
        Body: file.buffer,
        ContentType: file.mimetype
    });

    try {
        await s3Client.send(command);
        return `https://${env.S3_BUCKET_NAME}.s3.${env.AWS_REGION}.amazonaws.com/${fileName}`;
    } catch (err) {
        console.error("S3 Upload Error:", err);
        return null;
    }
}

module.exports = { uploadToS3 };
