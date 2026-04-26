export default function TaskList({ tasks, onToggleComplete, onRemoveTask }) {
  if (tasks.length === 0) {
    return <p className="empty-state">Add a task to get started.</p>
  }

  return (
    <ul className="task-list">
      {tasks.map((task) => (
        <li key={task.id} className={task.completed ? 'task-item completed' : 'task-item'}>
          <div>
            <strong>{task.title}</strong>
            <p>{task.category}</p>
          </div>
          <div className="task-actions">
            <button className="secondary-button" onClick={() => onToggleComplete(task.id)}>
              {task.completed ? 'Undo' : 'Done'}
            </button>
            <button className="danger-button" onClick={() => onRemoveTask(task.id)}>
              Remove
            </button>
          </div>
        </li>
      ))}
    </ul>
  )
}
