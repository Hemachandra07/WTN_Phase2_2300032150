const http = require('http');
const fs = require('fs');
const path = require('path');

const DATA_FILE = path.join(__dirname, 'students.json');
const PORT = process.env.PORT || 3001;

// Ensure sample student data exists (demonstrates fs + Buffer)
if (!fs.existsSync(DATA_FILE)) {
  const seed = [
    { studentId: 1, studentName: 'Aarav Sharma', department: 'CSE', email: 'aarav@wipro.edu', marks: 91.5 },
    { studentId: 2, studentName: 'Priya Nair', department: 'ECE', email: 'priya@wipro.edu', marks: 88.0 },
    { studentId: 3, studentName: 'Rohan Verma', department: 'IT', email: 'rohan@wipro.edu', marks: 76.5 },
  ];
  const buf = Buffer.from(JSON.stringify(seed, null, 2), 'utf8');
  fs.writeFileSync(DATA_FILE, buf);
}

const server = http.createServer((req, res) => {
  res.setHeader('Access-Control-Allow-Origin', '*');

  if (req.url === '/api/students' && req.method === 'GET') {
    res.writeHead(200, { 'Content-Type': 'application/json' });
    // Stream file contents directly to response (demonstrates Streams)
    fs.createReadStream(DATA_FILE).pipe(res);
    return;
  }

  if (req.url === '/health') {
    res.writeHead(200, { 'Content-Type': 'application/json' });
    res.end(JSON.stringify({ status: 'UP', runtime: process.version }));
    return;
  }

  res.writeHead(404, { 'Content-Type': 'application/json' });
  res.end(JSON.stringify({ error: 'Not Found' }));
});

if (require.main === module) {
  server.listen(PORT, () => console.log(`Node.js Student Server running at http://localhost:${PORT}/api/students`));
}

module.exports = { server, DATA_FILE };
