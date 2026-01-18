import React, { useState, useEffect } from 'react';

const UnitManagement = () => {
  const [units, setUnits] = useState([]);
  const [unitName, setUnitName] = useState("");
  const [loading, setLoading] = useState(false);

  // Hàm lấy danh sách đơn vị (GET)
  const fetchUnits = async () => {
    setLoading(true);
    try {
      const response = await fetch('http://localhost:8080/api/units');
      if (response.ok) {
        const data = await response.json();
        setUnits(data);
      }
    } catch (error) {
      console.error("Lỗi lấy dữ liệu:", error);
    } finally {
      setLoading(false);
    }
  };

  // Hàm thêm mới đơn vị (POST)
  const handleCreateUnit = async (e) => {
    e.preventDefault(); // Chặn trang web load lại
    
    if (!unitName.trim()) {
      alert("Vui lòng nhập tên đơn vị!");
      return;
    }

    try {
      const response = await fetch('http://localhost:8080/api/units', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ name: unitName }) // Gửi object { name: "..." }
      });

      if (response.ok) {
        setUnitName(""); // Xóa trống ô nhập sau khi thêm thành công
        fetchUnits();    // Gọi lại hàm lấy danh sách để cập nhật bảng ngay lập tức
      } else {
        alert("Lỗi khi thêm đơn vị! Kiểm tra lại Backend.");
      }
    } catch (error) {
      console.error("Lỗi kết nối:", error);
      alert("Không thể kết nối đến máy chủ.");
    }
  };

  useEffect(() => {
    fetchUnits();
  }, []);

  return (
    <div className="container mt-4">
      <div className="card shadow-sm mb-4">
        <div className="card-header bg-primary text-white">
          <h5 className="mb-0">Thêm Đơn Vị Tính Mới</h5>
        </div>
        <div className="card-body">
          <form onSubmit={handleCreateUnit} className="row g-3">
            <div className="col-md-8">
              <input
                type="text"
                className="form-control"
                placeholder="Ví dụ: Cái, Thùng, Kg..."
                value={unitName}
                onChange={(e) => setUnitName(e.target.value)}
              />
            </div>
            <div className="col-md-4">
              <button type="submit" className="btn btn-success w-100">
                <i className="bi bi-plus-circle"></i> Thêm mới
              </button>
            </div>
          </form>
        </div>
      </div>

      <div className="card shadow-sm">
        <div className="card-header bg-dark text-white">
          <h5 className="mb-0">Danh Sách Đơn Vị</h5>
        </div>
        <div className="card-body p-0">
          <table className="table table-striped table-hover mb-0">
            <thead className="table-light">
              <tr>
                <th width="10%">ID</th>
                <th>Tên Đơn Vị</th>
              </tr>
            </thead>
            <tbody>
              {loading ? (
                <tr><td colSpan="2" className="text-center">Đang tải dữ liệu...</td></tr>
              ) : units.length > 0 ? (
                units.map((unit) => (
                  <tr key={unit.id}>
                    <td>{unit.id}</td>
                    <td>{unit.name}</td>
                  </tr>
                ))
              ) : (
                <tr><td colSpan="2" className="text-center">Chưa có dữ liệu đơn vị.</td></tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};

export default UnitManagement;