import React, { useState, useEffect } from 'react'
import { userAPI } from '../services/api'
import { useAuth } from '../context/AuthContext'
import { useMessage } from '../context/MessageContext'
import { useConfirm } from '../context/ConfirmContext'
import VisualAnalytics from '../components/VisualAnalytics'


const AdminPanel = () => {
  const { user } = useAuth()
  const { showError, showSuccess } = useMessage()
  const { confirm } = useConfirm()
  const [activeTab, setActiveTab] = useState('analytics')
  const [users, setUsers] = useState([])
  const [showModal, setShowModal] = useState(false)
  const [modalType, setModalType] = useState('')
  const [selectedItem, setSelectedItem] = useState(null)
  const [formData, setFormData] = useState({})
  const [emailError, setEmailError] = useState('')

  useEffect(() => {
    fetchData()
  }, [activeTab])

  const fetchData = async () => {
    try {
      if (activeTab === 'users' && user?.role === 'ADMIN') {
        const response = await userAPI.getAllUsers()
        setUsers(response.data)
      }
    } catch (error) {
      console.error('Error fetching data:', error)
    }
  }

  const handleOpenModal = (type, item = null) => {
    setModalType(type)
    setSelectedItem(item)
    setFormData(item || {})
    setShowModal(true)
  }

  const handleCloseModal = () => {
    setShowModal(false)
    setSelectedItem(null)
    setFormData({})
  }

  const validateEmail = (email) => {
    if (!email.endsWith('@gmail.com')) {
      return 'Email must end with @gmail.com'
    }
    return ''
  }

  const handleFormChange = (e) => {
    const { name, value } = e.target
    setFormData({ ...formData, [name]: value })
    
    if (name === 'email') {
      setEmailError(validateEmail(value))
    }
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    
    // Validate email for user creation/update
    const emailValidation = validateEmail(formData.email)
    if (emailValidation) {
      showError(emailValidation)
      return
    }
    
    try {
      const userData = {
        username: formData.username,
        email: formData.email,
        password: formData.password || 'defaultPassword123',
        role: formData.role,
        active: formData.active !== undefined ? formData.active : true
      }
      
      if (selectedItem) {
        await userAPI.updateUser(selectedItem.id, userData)
        showSuccess('User updated successfully!')
      } else {
        await userAPI.createUser(userData)
        showSuccess('User created successfully!')
      }
      
      handleCloseModal()
      fetchData()
    } catch (error) {
      console.error('Error saving data:', error)
      showError(`Error saving user: ` + (error.response?.data?.message || error.message))
    }
  }

  const handleDelete = async (id) => {
    const confirmed = await confirm('Are you sure you want to delete this user?', 'Delete User')
    if (confirmed) {
      try {
        await userAPI.deleteUser(id)
        showSuccess('User deleted successfully!')
        fetchData()
      } catch (error) {
        console.error('Error deleting user:', error)
        showError('Error deleting user: ' + (error.response?.data?.message || error.message))
      }
    }
  }

  const UserManagement = () => (
    <div>
      <div className="flex justify-between items-center mb-4">
        <h2>User Management</h2>
        <button
          className="btn btn-primary"
          onClick={() => handleOpenModal('user')}
        >
          + Create User
        </button>
      </div>
      
      <div className="card">
        <table className="table">
          <thead>
            <tr>
              <th>Username</th>
              <th>Email</th>
              <th>Role</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {users.filter(u => u.role !== 'ADMIN' || u.id === user.id).map((userItem) => (
              <tr key={userItem.id}>
                <td>{userItem.username}</td>
                <td>{userItem.email}</td>
                <td>
                  <span className="chip chip-primary">{userItem.role}</span>
                </td>
                <td>
                  <span className={`chip ${userItem.active ? 'chip-success' : 'chip-danger'}`}>
                    {userItem.active ? 'Active' : 'Inactive'}
                  </span>
                </td>
                <td>
                  {userItem.role !== 'ADMIN' && (
                    <>
                      <button 
                        className="btn btn-secondary" 
                        style={{ marginRight: '5px' }}
                        onClick={() => handleOpenModal('user', userItem)}
                      >
                        Edit
                      </button>
                      <button 
                        className="btn btn-danger"
                        onClick={() => handleDelete(userItem.id)}
                      >
                        Delete
                      </button>
                    </>
                  )}
                  {userItem.role === 'ADMIN' && userItem.id === user.id && (
                    <span style={{ color: '#666' }}>Current Admin</span>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )

  return (
    <div className="container">
      <h1 className="mb-4">Admin Panel</h1>
      
      <div className="mb-4">
        {user?.role === 'ADMIN' && (
          <>
            <button 
              className={`btn ${activeTab === 'analytics' ? 'btn-primary' : 'btn-secondary'}`}
              onClick={() => setActiveTab('analytics')}
              style={{ marginRight: '10px' }}
            >
              Analytics
            </button>
            <button 
              className={`btn ${activeTab === 'users' ? 'btn-primary' : 'btn-secondary'}`}
              onClick={() => setActiveTab('users')}
            >
              User Management
            </button>
          </>
        )}
      </div>
      
      <div>
        {activeTab === 'analytics' && user?.role === 'ADMIN' && <VisualAnalytics />}
        {activeTab === 'users' && user?.role === 'ADMIN' && <UserManagement />}
      </div>

      {showModal && (
        <div className="modal">
          <div className="modal-content">
            <h3>{selectedItem ? 'Edit' : 'Create'} User</h3>
            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <input
                  className="form-control"
                  placeholder="Username"
                  name="username"
                  value={formData.username || ''}
                  onChange={handleFormChange}
                  required
                />
              </div>
              <div className="form-group">
                <input
                  className="form-control"
                  placeholder="Email (must end with @gmail.com)"
                  name="email"
                  type="email"
                  value={formData.email || ''}
                  onChange={handleFormChange}
                  required
                />
                {emailError && (
                  <small style={{ color: 'var(--danger)', fontSize: '12px', marginTop: '4px', display: 'block' }}>
                    {emailError}
                  </small>
                )}
              </div>
              <div className="form-group">
                <input
                  className="form-control"
                  placeholder="Password"
                  name="password"
                  type="password"
                  value={formData.password || ''}
                  onChange={handleFormChange}
                  required={!selectedItem}
                />
              </div>
              <div className="form-group">
                <select
                  className="form-control"
                  name="role"
                  value={formData.role || ''}
                  onChange={handleFormChange}
                  required
                >
                  <option value="">Select Role</option>
                  <option value="STUDENT">Student</option>
                  <option value="TEACHER">Teacher</option>
                </select>
              </div>
              <div className="form-group">
                <label style={{ display: 'flex', alignItems: 'center', cursor: 'pointer' }}>
                  <input
                    type="checkbox"
                    name="active"
                    checked={formData.active !== false}
                    onChange={(e) => setFormData({ ...formData, active: e.target.checked })}
                    style={{ marginRight: '10px' }}
                  />
                  Active User
                </label>
              </div>
              <div className="flex gap-2 mt-4">
                <button type="button" className="btn btn-secondary" onClick={handleCloseModal}>
                  Cancel
                </button>
                <button type="submit" className="btn btn-primary">
                  {selectedItem ? 'Update' : 'Create'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  )
}

export default AdminPanel