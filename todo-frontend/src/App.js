import React, { useEffect, useState } from 'react';
import './App.css';
import { getAllTasks, createTask, updateTask, deleteTask } from './api';

export default function App() {
  const [tasks, setTasks]         = useState([]);
  const [title, setTitle]         = useState('');
  const [error, setError]         = useState('');
  const [editId, setEditId]       = useState(null);
  const [editTitle, setEditTitle] = useState('');

  const fetchTasks = async () => {
    try {
      const res = await getAllTasks();
      setTasks(res.data);
    } catch {
      setError('Failed to load tasks.');
    }
  };

  useEffect(() => { fetchTasks(); }, []);

  const handleAdd = async (e) => {
    e.preventDefault();
    if (!title.trim()) { setError('Title cannot be empty.'); return; }
    try {
      await createTask({ title: title.trim(), status: false });
      setTitle('');
      setError('');
      fetchTasks();
    } catch (err) {
      setError(err.response?.data?.title || 'Failed to create task.');
    }
  };

  const handleToggle = async (task) => {
    try {
      await updateTask(task.id, { title: task.title, status: !task.status });
      fetchTasks();
    } catch {
      setError('Failed to update task.');
    }
  };

  const handleDelete = async (id) => {
    try {
      await deleteTask(id);
      fetchTasks();
    } catch {
      setError('Failed to delete task.');
    }
  };

  const startEdit = (task) => {
    setEditId(task.id);
    setEditTitle(task.title);
  };

  const handleEditSave = async (task) => {
    if (!editTitle.trim()) { setError('Title cannot be empty.'); return; }
    try {
      await updateTask(task.id, { title: editTitle.trim(), status: task.status });
      setEditId(null);
      setError('');
      fetchTasks();
    } catch {
      setError('Failed to update task.');
    }
  };

  return (
    <div className="app">
      <h1 className="app-title">📝 Todo List</h1>

      <form className="add-form" onSubmit={handleAdd}>
        <input
          className="add-input"
          type="text"
          placeholder="Add a new task..."
          value={title}
          onChange={(e) => setTitle(e.target.value)}
        />
        <button className="btn btn-add" type="submit">Add</button>
      </form>

      {error && <p className="error">{error}</p>}

      {tasks.length === 0 ? (
        <p className="empty">No tasks yet. Add one above!</p>
      ) : (
        <ul className="task-list">
          {tasks.map((task) => (
            <li key={task.id} className={`task-item ${task.status ? 'done' : ''}`}>
              <input
                type="checkbox"
                checked={task.status}
                onChange={() => handleToggle(task)}
                className="task-checkbox"
              />

              {editId === task.id ? (
                <input
                  className="edit-input"
                  value={editTitle}
                  onChange={(e) => setEditTitle(e.target.value)}
                  onKeyDown={(e) => e.key === 'Enter' && handleEditSave(task)}
                  autoFocus
                />
              ) : (
                <span className="task-title">{task.title}</span>
              )}

              <div className="task-actions">
                {editId === task.id ? (
                  <button className="btn btn-save" onClick={() => handleEditSave(task)}>Save</button>
                ) : (
                  <button className="btn btn-edit" onClick={() => startEdit(task)}>Edit</button>
                )}
                <button className="btn btn-delete" onClick={() => handleDelete(task.id)}>Delete</button>
              </div>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
