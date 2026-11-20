
<%@ page import="java.util.List,java.util.Map" %>
<%
    if (session.getAttribute("adminLoggedIn") == null ||
        !Boolean.TRUE.equals(session.getAttribute("adminLoggedIn"))) {
        response.sendRedirect("admin_login.html");
        return;
    }

    List<Map<String, Object>> hotels =
        (List<Map<String, Object>>) request.getAttribute("hotels");

    if (hotels == null) {
        response.sendRedirect("adminDashboard");
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Stay Smart | Admin Dashboard</title>
    <style>
        * { box-sizing: border-box; }
        body {
            margin: 0;
            font-family: Arial, sans-serif;
            background: #f3f5fa;
            color: #18233d;
        }
        header {
            background: #101b35;
            color: white;
            padding: 22px 5%;
            display: flex;
            justify-content: space-between;
            align-items: center;
            flex-wrap: wrap;
            gap: 15px;
        }
        header h1 { margin: 0; color: #e5c27a; }
        header a {
            color: white;
            text-decoration: none;
            margin-left: 16px;
        }
        main { max-width: 1200px; margin: 30px auto; padding: 0 20px; }
        .intro { margin-bottom: 25px; }
        .stats { display: flex; gap: 15px; flex-wrap: wrap; margin-bottom: 25px; }
        .stat, .hotel {
            background: white;
            border-radius: 12px;
            padding: 20px;
            box-shadow: 0 4px 18px #14213d12;
        }
        .stat { flex: 1; min-width: 160px; }
        .stat strong { display: block; font-size: 28px; color: #b58a36; margin-top: 8px; }
        .hotel { margin-bottom: 25px; }
        .hotel h2 { margin-top: 0; }
        .hotel-photo {
            width: 100%; max-height: 260px; object-fit: cover;
            border-radius: 9px; background: #e9edf5;
        }
        .rooms { display: grid; grid-template-columns: repeat(auto-fit,minmax(220px,1fr)); gap: 15px; margin-top: 18px; }
        .room { border: 1px solid #e4e8f0; padding: 14px; border-radius: 10px; }
        .room img { width: 100%; height: 150px; object-fit: cover; border-radius: 7px; }
        .price { color: #9b7426; font-weight: bold; }
        .empty { background: white; padding: 25px; border-radius: 10px; }
        @media(max-width:600px) { header a { margin-left: 0; margin-right: 12px; } }
    </style>
</head>
<body>
<header>
    <h1>Stay Smart</h1>
    <nav>
        <a href="admin_dashboard.html">Old Dashboard</a>
        <a href="add_hotel.html">Add Hotel</a>
        <a href="hotelList">Add Room</a>
        <a href="adminBookings">Bookings</a>
        <a href="admin_login.html">Logout</a>
    </nav>
</header>

<main>
    <section class="intro">
        <h2>Admin Dashboard</h2>
        <p>Manage your hotels and view room information stored in MySQL.</p>
    </section>

    <section class="stats">
        <div class="stat">Total Hotels<strong><%= hotels.size() %></strong></div>
        <div class="stat">Total Rooms
            <strong><%
                int totalRooms = 0;
                for (Map<String, Object> hotel : hotels) {
                    List<Map<String, Object>> rooms =
                        (List<Map<String, Object>>) hotel.get("rooms");
                    if (rooms != null) totalRooms += rooms.size();
                }
                out.print(totalRooms);
            %></strong>
        </div>
    </section>

    <% if (hotels.isEmpty()) { %>
        <div class="empty">No hotels found in the database.</div>
    <% } else {
        for (Map<String, Object> hotel : hotels) {
            List<Map<String, Object>> rooms =
                (List<Map<String, Object>>) hotel.get("rooms");
    %>
        <section class="hotel">
            <h2><%= hotel.get("hotel_name") %></h2>
            <p><strong>Location:</strong> <%= hotel.get("location") %></p>
            <p><strong>Contact:</strong> <%= hotel.get("contact") %></p>

            <% if (hotel.get("hotel_photo") != null &&
                   !hotel.get("hotel_photo").toString().isBlank()) { %>
                <img class="hotel-photo"
                     src="<%= hotel.get("hotel_photo") %>"
                     alt="Hotel photo">
            <% } %>

            <h3>Rooms</h3>
            <% if (rooms == null || rooms.isEmpty()) { %>
                <p>No rooms added for this hotel.</p>
            <% } else { %>
                <div class="rooms">
                <% for (Map<String, Object> room : rooms) { %>
                    <article class="room">
                        <% if (room.get("photo") != null &&
                               !room.get("photo").toString().isBlank()) { %>
                            <img src="<%= room.get("photo") %>" alt="Room photo">
                        <% } %>
                        <h4>Room <%= room.get("room_number") %></h4>
                        <p><strong>Type:</strong> <%= room.get("room_type") %></p>
                        <p class="price">Price: â‚¹<%= room.get("price") %></p>
                        <p><strong>Availability:</strong> <%= room.get("availability") %></p>
                    </article>
                <% } %>
                </div>
            <% } %>
        </section>
    <%  }
       }
    %>
</main>
</body>
</html>


