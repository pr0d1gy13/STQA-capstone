const express = require('express');
const path = require('path');
const app = express();
const PORT = 3000;

app.use(express.json());
app.use(express.static(path.join(__dirname, 'public')));

let nextId = 3;
let tasks = [
  { id: 1, title: 'Setup CI Pipeline', description: 'Configure Jenkinsfile for STQA', priority: 'High', dueDate: '2026-12-20', status: 'To Do' },
  { id: 2, title: 'Write JMeter Plan', description: 'Add 3 load test scenarios', priority: 'Medium', dueDate: '2026-12-22', status: 'In Progress' }
];

// Login endpoint
app.post('/api/login', (req, res) => {
  const { username, password } = req.body;
  if (username === 'admin' && password === 'admin123') {
    return res.json({ success: true, token: 'taskflow-session-token', user: 'admin' });
  }
  return res.status(401).json({ success: false, message: 'Invalid username or password' });
});

// Get all tasks (supports ?search= and ?status=)
app.get('/api/tasks', (req, res) => {
  let result = [...tasks];
  const { search, status } = req.query;
  if (search) {
    result = result.filter(t => t.title.toLowerCase().includes(search.toLowerCase()));
  }
  if (status && status !== 'All') {
    result = result.filter(t => t.status === status);
  }
  res.json(result);
});

// Create task
app.post('/api/tasks', (req, res) => {
  const { title, description, priority, dueDate } = req.body;
  if (!title || !title.trim()) {
    return res.status(400).json({ message: 'Task title is required' });
  }
  const newTask = {
    id: nextId++,
    title: title.trim(),
    description: description || '',
    priority: priority || 'Medium',
    dueDate: dueDate || '',
    status: 'To Do'
  };
  tasks.push(newTask);
  res.status(201).json(newTask);
});

// Update task (edit details or status)
app.put('/api/tasks/:id', (req, res) => {
  const id = parseInt(req.params.id, 10);
  const task = tasks.find(t => t.id === id);
  if (!task) return res.status(404).json({ message: 'Task not found' });

  const { title, description, priority, dueDate, status } = req.body;
  if (title !== undefined) task.title = title;
  if (description !== undefined) task.description = description;
  if (priority !== undefined) task.priority = priority;
  if (dueDate !== undefined) task.dueDate = dueDate;
  if (status !== undefined) task.status = status;

  res.json(task);
});

// Delete task
app.delete('/api/tasks/:id', (req, res) => {
  const id = parseInt(req.params.id, 10);
  const idx = tasks.findIndex(t => t.id === id);
  if (idx === -1) return res.status(404).json({ message: 'Task not found' });
  tasks.splice(idx, 1);
  res.json({ message: 'Task deleted' });
});

app.listen(PORT, () => {
  console.log(`TaskFlow running at http://localhost:${PORT}`);
});