import React from 'react';
import { BrowserRouter, Routes, Route, Link } from 'react-router-dom';
import UnitManagement from './master_data/UnitManagement';

function App() {
  return (
    <BrowserRouter>
      <nav className="navbar navbar-expand-lg navbar-dark bg-dark mb-4">
        <div className="container">
          <Link className="navbar-brand" to="/">POS SYSTEM</Link>
          <div className="navbar-nav">
            <Link className="nav-link" to="/quan-ly-don-vi">Đơn vị tính</Link>
          </div>
        </div>
      </nav>

      <div className="container">
        <Routes>
          <Route path="/quan-ly-don-vi" element={<UnitManagement />} />
          <Route path="/" element={<h1 className="text-center mt-5">Trang chủ POS</h1>} />
        </Routes>
      </div>
    </BrowserRouter>
  );
}

export default App;