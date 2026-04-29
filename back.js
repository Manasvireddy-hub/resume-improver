const express = require("express");
const cors = require("cors");
const multer = require("multer");

const app = express();

// ✅ Middleware
app.use(cors());
app.use(express.json());

// ✅ Home route (test)
app.get("/", (req, res) => {
    res.send("Server is working!");
});

// ✅ API route (for frontend fetch)
app.get("/api", (req, res) => {
    res.send("Hello from backend!");
});

// ✅ Multer setup (file upload)
const storage = multer.diskStorage({
    destination: function (req, file, cb) {
        cb(null, "uploads/"); // folder name
    },
    filename: function (req, file, cb) {
        cb(null, Date.now() + "-" + file.originalname);
    }
});

const upload = multer({ storage: storage });

// ✅ Upload route
app.post("/upload", upload.single("file"), (req, res) => {
    res.send("File uploaded successfully!");
});

// ✅ Start server
const PORT = 5000;
app.listen(PORT, () => {
    console.log(`Server running on http://localhost:${PORT}`);
});