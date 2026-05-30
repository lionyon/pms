const express = require('express');
const cors = require('cors');
const path = require('path');

const projectsRouter = require('./routes/projects');
const phasesRouter = require('./routes/phases');
const tasksRouter = require('./routes/tasks');
const milestonesRouter = require('./routes/milestones');
const suppliersRouter = require('./routes/suppliers');
const documentsRouter = require('./routes/documents');
const qualityRouter = require('./routes/quality');
const issuesRouter = require('./routes/issues');
const dashboardRouter = require('./routes/dashboard');

const app = express();
const PORT = process.env.PORT || 3001;

app.use(cors());
app.use(express.json());

app.use('/api/projects', projectsRouter);
app.use('/api/phases', phasesRouter);
app.use('/api/tasks', tasksRouter);
app.use('/api/milestones', milestonesRouter);
app.use('/api/suppliers', suppliersRouter);
app.use('/api/documents', documentsRouter);
app.use('/api/quality', qualityRouter);
app.use('/api/issues', issuesRouter);
app.use('/api/dashboard', dashboardRouter);

app.listen(PORT, () => {
  console.log(`Server running on http://localhost:${PORT}`);
});