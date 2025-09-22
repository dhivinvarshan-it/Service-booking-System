<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
    Boolean isAdmin = (Boolean) session.getAttribute("isAdmin");
    if (isAdmin == null || !isAdmin) {
        response.sendRedirect("login.html");
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Admin Dashboard - DK Rental</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;600;700&display=swap" rel="stylesheet">
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.5/font/bootstrap-icons.css">
  <style>
    body { 
      font-family: 'Poppins', sans-serif; 
      background-color: #0b0b0b; 
      color: #fff;
      display: flex;
      flex-direction: column;
      min-height: 100vh;
    }
    .navbar { background: rgba(0,0,0,0.85); backdrop-filter: blur(6px); }
    .navbar-brand { font-weight: 700; font-size: 1.6rem; color: #ff4d4d !important; }

    .dashboard-container {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
      gap: 20px;
      margin: 30px auto;
      max-width: 900px;
      justify-items: center;
      justify-content: center;
    }

    .dashboard-card {
      width: 100%;
      max-width: 250px;
      background: rgba(255,255,255,0.05);
      border: 1px solid rgba(255,255,255,0.1);
      border-radius: 15px;
      padding: 25px;
      text-align: center;
      cursor: pointer;
      transition: all 0.3s ease-in-out;
    }

    .dashboard-card:hover {
      transform: translateY(-5px);
      box-shadow: 0 0 15px #ff4d4d;
    }

    .dashboard-card i {
      font-size: 2rem;
      color: #ff4d4d;
      margin-bottom: 10px;
    }

    .dashboard-card.logout-card i {
      color: #ff0000;
    }

    .dashboard-card.logout-card:hover {
      box-shadow: 0 0 15px #ff0000;
    }

    .modal-content { background-color: #1a1a1a; color: white; }
    .btn-custom { background-color: #ff4d4d; color: #fff; border: none; }
    .btn-custom:hover { background-color: #e04444; }

    footer {
      margin-top: auto;
      background-color: #000;
      padding: 15px 0;
    }
    footer p { margin: 0; color: #bbb; }
  </style>
</head>
<body>

<!-- Navbar -->
<nav class="navbar navbar-expand-lg navbar-dark sticky-top shadow-sm">
  <div class="container-fluid">
    <a class="navbar-brand" href="#">DK-Admin</a>
  </div>
</nav>

<!-- Dashboard Cards -->
<div class="container dashboard-container">
  <div class="dashboard-card" onclick="loadData('users')">
    <i class="bi bi-people-fill"></i>
    <h5>User Details</h5>
  </div>
  <div class="dashboard-card" onclick="loadData('bookings')">
    <i class="bi bi-tools"></i>
    <h5>Service Bookings</h5>
  </div>
  <div class="dashboard-card" onclick="loadData('spare_bookings')">
    <i class="bi bi-gear-fill"></i>
    <h5>Spare Bookings</h5>
  </div>
  <div class="dashboard-card" onclick="loadData('car_booking')">
    <i class="bi bi-car-front-fill"></i>
    <h5>Car Bookings</h5>
  </div>
  <div class="dashboard-card" onclick="loadData('bike_booking')">
    <i class="bi bi-bicycle"></i>
    <h5>Bike Bookings</h5>
  </div>
  <div class="dashboard-card logout-card" onclick="logout()">
    <i class="bi bi-box-arrow-right"></i>
    <h5>Logout</h5>
  </div>
</div>

<!-- Modal -->
<div class="modal fade" id="dataModal" tabindex="-1">
  <div class="modal-dialog modal-xl modal-dialog-scrollable">
    <div class="modal-content">
      <div class="modal-header">
        <h5 class="modal-title" id="modalTitle">Details</h5>
        <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
      </div>
      <div class="modal-body">
        <div id="modalContent">Loading...</div>
        <div class="mt-3">
          <button class="btn btn-custom" onclick="showAddForm()">Add New</button>
        </div>
        <div id="addFormContainer" style="display:none;" class="mt-3">
          <form id="addForm"></form>
          <div class="mt-2">
            <button class="btn btn-success" onclick="submitAddForm()">Save</button>
            <button class="btn btn-secondary" onclick="hideAddForm()">Cancel</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</div>

<!-- Footer -->
<footer class="text-center">
  <p>&copy; 2025 DK-Rental Admin Panel. All Rights Reserved.</p>
</footer>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script>
let currentType = "";

function loadData(type) {
  currentType = type;
  document.getElementById('modalTitle').innerText = type.toUpperCase() + " DETAILS";
  document.getElementById('modalContent').innerHTML = "<p class='text-center'>Loading...</p>";
  
  fetch("AdminServlet?action=fetch&type=" + type)
    .then(res => res.text())
    .then(data => {
      document.getElementById('modalContent').innerHTML = data;
    })
    .catch(err => {
      document.getElementById('modalContent').innerHTML = "<p class='text-danger text-center'>Error loading data.</p>";
    });

  new bootstrap.Modal(document.getElementById('dataModal')).show();
}

function showAddForm() {
  const form = document.getElementById("addForm");
  form.innerHTML = "";

  if (currentType === "users") {
    form.innerHTML = `
      <input class="form-control mb-2" name="name" placeholder="Name" required>
      <input class="form-control mb-2" name="email" placeholder="Email" required>
      <input class="form-control mb-2" name="phone" placeholder="Phone">
      <input class="form-control mb-2" name="password" placeholder="Password" required>
      <input class="form-control mb-2" name="confirmpassword" placeholder="Confirm Password" required>
    `;
  } else if (currentType === "bike_booking") {
    form.innerHTML = `
      <input class="form-control mb-2" name="name" placeholder="User Name" required>
      <input class="form-control mb-2" name="bikename" placeholder="Bike Name" required>
      <input class="form-control mb-2" name="quantity" placeholder="Quantity" type="number" required>
      <input class="form-control mb-2" name="date" type="date" required>
      <input class="form-control mb-2" name="rent" placeholder="Rent" type="number" required>
    `;
  } else if (currentType === "car_booking") {
    form.innerHTML = `
      <input class="form-control mb-2" name="car_name" placeholder="Car Name" required>
      <input class="form-control mb-2" name="user_name" placeholder="User Name" required>
      <input class="form-control mb-2" name="start_date" type="date" required>
      <input class="form-control mb-2" name="end_date" type="date" required>
      <input class="form-control mb-2" name="contact" placeholder="Contact" required>
      <input class="form-control mb-2" name="price_per_day" placeholder="Price Per Day" type="number" required>
    `;
  } else if (currentType === "spare_bookings") {
    form.innerHTML = `
      <input class="form-control mb-2" name="buyerName" placeholder="Buyer Name" required>
      <input class="form-control mb-2" name="buyerContact" placeholder="Buyer Contact">
      <input class="form-control mb-2" name="spareName" placeholder="Spare Name" required>
      <input class="form-control mb-2" name="price" placeholder="Price" type="number" required>
      <input class="form-control mb-2" name="quantity" placeholder="Quantity" type="number" required>
      <input class="form-control mb-2" name="totalAmount" placeholder="Total Amount" type="number" required>
    `;
  } else if (currentType === "bookings") {
    form.innerHTML = `
      <input class="form-control mb-2" name="service" placeholder="Service" required>
      <input class="form-control mb-2" name="name" placeholder="Customer Name" required>
      <input class="form-control mb-2" name="contact" placeholder="Contact">
      <input class="form-control mb-2" name="vehicle" placeholder="Vehicle">
      <input class="form-control mb-2" name="date" type="date">
      <input class="form-control mb-2" name="time" placeholder="Time">
      <input class="form-control mb-2" name="price" placeholder="Price" type="number">
    `;
  }

  document.getElementById("addFormContainer").style.display = "block";
}

function hideAddForm() {
  document.getElementById("addFormContainer").style.display = "none";
}

function submitAddForm() {
  const form = document.getElementById("addForm");
  const formData = new FormData(form);
  formData.append("action", "add");
  formData.append("type", currentType);

  fetch("AdminServlet", {
    method: "POST",
    body: new URLSearchParams(formData)
  })
  .then(res => res.text())
  .then(msg => { alert(msg); hideAddForm(); loadData(currentType); })
  .catch(err => alert("Save error: " + err));
}

function logout() {
  if (confirm("Are you sure you want to log out?")) {
    fetch("logout.jsp", { method: "POST" })
      .then(() => {
        window.location.href = "login.html";
      })
      .catch(err => alert("Logout error: " + err));
  }
}

function deleteData(type, id) {
  if (!confirm("Delete record?")) return;
  const params = new URLSearchParams();
  params.append("action", "delete");
  params.append("type", type);
  params.append("id", id);

  fetch("AdminServlet", {
    method: "POST",
    body: params
  })
  .then(res => res.text())
  .then(msg => { alert(msg); loadData(type); })
  .catch(err => alert("Delete error: " + err));
}
</script>

</body>
</html>
