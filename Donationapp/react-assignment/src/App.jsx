import { useMemo, useState } from 'react'
import './App.css'
import AddTaskForm from './components/AddTaskForm.jsx'
import TaskFilter from './components/TaskFilter.jsx'
import TaskList from './components/TaskList.jsx'

const initialTasks = [
  { id: 'task-1', title: 'Review course notes', category: 'Study', completed: false },
  { id: 'task-2', title: 'Prepare presentation', category: 'Work', completed: true },
]

function App() {
  const [tasks, setTasks] = useState(initialTasks)
  const [searchText, setSearchText] = useState('')
  const [status, setStatus] = useState('all')

  const filteredTasks = useMemo(() => {
    return tasks.filter((task) => {
      const matchesSearch = task.title.toLowerCase().includes(searchText.toLowerCase())
      const matchesStatus =
        status === 'all' ||
        (status === 'active' && !task.completed) ||
        (status === 'completed' && task.completed)
      return matchesSearch && matchesStatus
    })
  }, [tasks, searchText, status])

  const completedCount = tasks.filter((task) => task.completed).length

  const addTask = ({ title, category }) => {
    const newTask = {
      id: `task-${Date.now()}`,
      title,
      category,
      completed: false,
    }
    setTasks((prev) => [newTask, ...prev])
  }

  const toggleComplete = (taskId) => {
    setTasks((prev) =>
      prev.map((task) =>
        task.id === taskId ? { ...task, completed: !task.completed } : task,
      ),
    )
  }

  const removeTask = (taskId) => {
    setTasks((prev) => prev.filter((task) => task.id !== taskId))
  }

  return (
    <div className="page-shell">
      <header className="app-header">
        <div>
          <p className="eyebrow">React Assignment</p>
          <h1>Task Planner</h1>
          <p className="subtitle">
            Add tasks, track progress, and filter work items in a clean React interface.
          </p>
        </div>

        <div className="summary-card">
          <div>
            <strong>{tasks.length}</strong>
            <span>Total tasks</span>
          </div>
          <div>
            <strong>{completedCount}</strong>
            <span>Completed</span>
          </div>
          <div>
            <strong>{tasks.length - completedCount}</strong>
            <span>Open</span>
          </div>
        </div>
      </header>

      <main className="dashboard-grid">
        <section className="panel panel-primary">
          <h2>Create a new task</h2>
          <AddTaskForm onAddTask={addTask} />
        </section>

        <section className="panel panel-secondary">
          <div className="panel-header">
            <h2>Task list</h2>
            <span>{filteredTasks.length} items shown</span>
          </div>
          <TaskFilter
            searchText={searchText}
            status={status}
            onSearchChange={setSearchText}
            onStatusChange={setStatus}
          />
          <TaskList tasks={filteredTasks} onToggleComplete={toggleComplete} onRemoveTask={removeTask} />
        </section>
      </main>
    </div>
  )
}

export default App
