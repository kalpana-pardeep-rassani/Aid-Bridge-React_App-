import { useState } from 'react'

const initialForm = {
  title: '',
  category: '',
}

export default function AddTaskForm({ onAddTask }) {
  const [form, setForm] = useState(initialForm)

  const handleChange = (event) => {
    const { name, value } = event.target
    setForm((prev) => ({ ...prev, [name]: value }))
  }

  const handleSubmit = (event) => {
    event.preventDefault()
    if (!form.title.trim()) return
    onAddTask({ title: form.title.trim(), category: form.category.trim() || 'General' })
    setForm(initialForm)
  }

  return (
    <form className="task-form" onSubmit={handleSubmit}>
      <div className="field-group">
        <label htmlFor="title">Task</label>
        <input
          id="title"
          name="title"
          type="text"
          value={form.title}
          onChange={handleChange}
          placeholder="Enter a new task"
          autoComplete="off"
        />
      </div>

      <div className="field-group">
        <label htmlFor="category">Category</label>
        <input
          id="category"
          name="category"
          type="text"
          value={form.category}
          onChange={handleChange}
          placeholder="Work, Home, Health..."
          autoComplete="off"
        />
      </div>

      <button type="submit" className="primary-button">
        Add task
      </button>
    </form>
  )
}
