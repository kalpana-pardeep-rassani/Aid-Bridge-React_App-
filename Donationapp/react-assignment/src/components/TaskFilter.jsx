export default function TaskFilter({ searchText, status, onSearchChange, onStatusChange }) {
  return (
    <div className="filter-panel">
      <div className="field-group filter-field">
        <label htmlFor="search">Search</label>
        <input
          id="search"
          type="search"
          value={searchText}
          onChange={(event) => onSearchChange(event.target.value)}
          placeholder="Search tasks"
        />
      </div>

      <div className="field-group filter-field">
        <label htmlFor="status">Status</label>
        <select id="status" value={status} onChange={(event) => onStatusChange(event.target.value)}>
          <option value="all">All</option>
          <option value="active">Active</option>
          <option value="completed">Completed</option>
        </select>
      </div>
    </div>
  )
}
