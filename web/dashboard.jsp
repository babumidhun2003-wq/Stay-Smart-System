```jsp
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<%
    jakarta.servlet.http.HttpSession userSession = request.getSession(false);

    if (userSession == null ||
        userSession.getAttribute("username") == null) {
        response.sendRedirect("login.html");
        return;
    }

    String username = (String) userSession.getAttribute("username");

    List<Map<String, Object>> hotels =
        (List<Map<String, Object>>) request.getAttribute("hotels");
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Customer Dashboard | Stay Smart</title>

    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        body {
            font-family: Arial, Helvetica, sans-serif;
            background: #f1f5f9;
            color: #172554;
        }

        .layout {
            display: flex;
            min-height: 100vh;
        }

        /* Sidebar */
        .sidebar {
            width: 245px;
            background: #0f172a;
            color: white;
            padding: 30px 18px;
            flex-shrink: 0;
        }

        .brand {
            color: #fbbf24;
            font-size: 25px;
            font-weight: bold;
            margin-bottom: 12px;
        }

        .brand-subtitle {
            color: #cbd5e1;
            font-size: 13px;
            margin-bottom: 38px;
        }

        .nav-link {
            display: block;
            color: #e2e8f0;
            text-decoration: none;
            padding: 14px 15px;
            margin-bottom: 10px;
            border-radius: 9px;
            transition: 0.2s;
        }

        .nav-link:hover,
        .nav-link.active {
            background: #1e40af;
            color: white;
        }

        .logout-link {
            margin-top: 30px;
            background: #7f1d1d;
        }

        /* Main content */
        .main {
            flex: 1;
            min-width: 0;
            padding: 30px;
        }

        .topbar {
            display: flex;
            align-items: center;
            justify-content: space-between;
            gap: 15px;
            flex-wrap: wrap;
            margin-bottom: 30px;
        }

        .topbar h1 {
            font-size: 28px;
            color: #0f172a;
            margin-bottom: 8px;
        }

        .topbar p {
            color: #64748b;
            line-height: 1.5;
        }

        .welcome-user {
            background: white;
            padding: 12px 18px;
            border-radius: 12px;
            border: 1px solid #e2e8f0;
            font-weight: bold;
        }

        .welcome-user span {
            color: #1d4ed8;
        }

        /* Dashboard cards */
        .quick-links {
            display: grid;
            grid-template-columns: repeat(3, minmax(0, 1fr));
            gap: 22px;
            margin-bottom: 35px;
        }

        .quick-card {
            display: flex;
            flex-direction: column;
            align-items: flex-start;
            background: white;
            border: 1px solid #e2e8f0;
            border-radius: 18px;
            padding: 25px;
            text-decoration: none;
            color: #172554;
            box-shadow: 0 7px 22px rgba(15, 23, 42, 0.06);
            transition: transform 0.2s, box-shadow 0.2s;
            min-height: 245px;
        }

        .quick-card:hover {
            transform: translateY(-5px);
            box-shadow: 0 14px 28px rgba(15, 23, 42, 0.12);
        }

        .quick-icon {
            display: flex;
            align-items: center;
            justify-content: center;
            width: 52px;
            height: 52px;
            border-radius: 14px;
            background: #dbeafe;
            color: #1d4ed8;
            font-size: 25px;
            font-weight: bold;
        }

        .bookings-card .quick-icon {
            background: #e0e7ff;
            color: #4338ca;
        }

        .payments-card .quick-icon {
            background: #fef3c7;
            color: #92400e;
        }

        .quick-card h2 {
            font-size: 21px;
            margin-top: 20px;
            margin-bottom: 10px;
        }

        .quick-card p {
            color: #64748b;
            line-height: 1.6;
            font-size: 14px;
            margin-bottom: 20px;
        }

        .quick-action {
            color: #1d4ed8;
            font-weight: bold;
            margin-top: auto;
        }

        /* Hotel section */
        .section-title {
            color: #0f172a;
            font-size: 23px;
            margin-bottom: 18px;
        }

        .hotel-list {
            display: grid;
            grid-template-columns: repeat(2, minmax(0, 1fr));
            gap: 20px;
        }

        .hotel-card {
            background: white;
            padding: 22px;
            border-radius: 15px;
            border: 1px solid #e2e8f0;
            box-shadow: 0 5px 16px rgba(15, 23, 42, 0.04);
        }

        .hotel-card h3 {
            font-size: 19px;
            margin-bottom: 10px;
            color: #0f172a;
        }

        .hotel-card p {
            color: #64748b;
            margin: 8px 0;
            line-height: 1.5;
            overflow-wrap: anywhere;
        }

        .room-item {
            margin-top: 15px;
            padding: 14px;
            border-radius: 10px;
            background: #f8fafc;
            border: 1px solid #e2e8f0;
        }

        .room-item strong {
            color: #1e3a8a;
        }

        .empty-message {
            background: white;
            border: 1px solid #e2e8f0;
            padding: 22px;
            border-radius: 12px;
            color: #64748b;
        }

        .footer {
            margin-top: 35px;
            padding: 20px 0;
            border-top: 1px solid #e2e8f0;
            color: #64748b;
            font-size: 13px;
        }

        /* Responsive design */
        @media (max-width: 1000px) {
            .quick-links {
                grid-template-columns: repeat(2, minmax(0, 1fr));
            }

            .hotel-list {
                grid-template-columns: 1fr;
            }
        }

        @media (max-width: 650px) {
            .layout {
                flex-direction: column;
            }

            .sidebar {
                width: 100%;
                padding: 20px;
            }

            .brand-subtitle {
                margin-bottom: 20px;
            }

            .main {
                padding: 20px;
            }

            .quick-links {
                grid-template-columns: 1fr;
            }

            .topbar h1 {
                font-size: 24px;
            }
        }
    </style>
</head>

<body>

<div class="layout">

    <!-- Sidebar -->
    <aside class="sidebar">

        <div class="brand">STAY SMART</div>
        <div class="brand-subtitle">Your stay, made smarter.</div>

        <a href="hotels" class="nav-link active">Dashboard / Hotels</a>
        <a href="myBookings" class="nav-link">My Bookings</a>
        <a href="myBookings" class="nav-link">Payments</a>

        <a href="logout" class="nav-link logout-link">Logout</a>

    </aside>

    <!-- Main content -->
    <main class="main">

        <header class="topbar">
            <div>
                <h1>Customer Dashboard</h1>
                <p>Welcome to Stay Smart. Find your perfect hotel and book your room.</p>
            </div>

            <div class="welcome-user">
                Welcome, <span><%= username %></span>
            </div>
        </header>

        <!-- Three working dashboard links -->
        <section class="quick-links">

            <a href="hotels" class="quick-card hotels-card">
                <div class="quick-icon">H</div>
                <h2>Hotels</h2>
                <p>Explore available hotels and room options.</p>
                <span class="quick-action">Explore Hotels &rarr;</span>
            </a>

            <a href="myBookings" class="quick-card bookings-card">
                <div class="quick-icon">B</div>
                <h2>My Bookings</h2>
                <p>View and manage your hotel bookings.</p>
                <span class="quick-action">View Bookings &rarr;</span>
            </a>

            <a href="myBookings" class="quick-card payments-card">
                <div class="quick-icon">P</div>
                <h2>Payments</h2>
                <p>Check your booking payment details and use Pay Now for a booking.</p>
                <span class="quick-action">View Payments &rarr;</span>
            </a>

        </section>

        <!-- Hotel and room data supplied by HotelServlet -->
        <section>
            <h2 class="section-title">Available Hotels &amp; Rooms</h2>

            <%
                if (hotels != null && !hotels.isEmpty()) {
            %>

            <div class="hotel-list">

                <%
                    for (Map<String, Object> hotel : hotels) {
                        String hotelName = String.valueOf(
                            hotel.get("hotel_name") == null
                                ? "Hotel"
                                : hotel.get("hotel_name")
                        );

                        String location = String.valueOf(
                            hotel.get("location") == null
                                ? "Location not available"
                                : hotel.get("location")
                        );

                        String contact = String.valueOf(
                            hotel.get("contact") == null
                                ? "Not available"
                                : hotel.get("contact")
                        );

                        Object roomsObject = hotel.get("rooms");

                        List<Map<String, Object>> rooms = null;

                        if (roomsObject instanceof List<?>) {
                            rooms = (List<Map<String, Object>>) roomsObject;
                        }
                %>

                <article class="hotel-card">

                    <h3><%= hotelName %></h3>
                    <p><strong>Location:</strong> <%= location %></p>
                    <p><strong>Contact:</strong> <%= contact %></p>

                    <%
                        if (rooms != null && !rooms.isEmpty()) {
                            for (Map<String, Object> room : rooms) {
                    %>

                    <div class="room-item">
                        <p>
                            <strong>Room:</strong>
                            <%= room.get("room_number") %>
                        </p>

                        <p>
                            <strong>Type:</strong>
                            <%= room.get("room_type") %>
                        </p>

                        <p>
                            <strong>Price:</strong>
                            &#8377;<%= room.get("price") %>
                        </p>

                        <p>
                            <strong>Status:</strong>
                            <%= (room.get("availability") != null
                                && "1".equals(
                                    String.valueOf(room.get("availability"))
                                ))
                                ? "Available"
                                : "Currently unavailable" %>
                        </p>
                    </div>

                    <%
                            }
                        } else {
                    %>

                    <p>No rooms are currently listed for this hotel.</p>

                    <%
                        }
                    %>

                </article>

                <%
                    }
                %>

            </div>

            <%
                } else {
            %>

            <div class="empty-message">
                Hotel information is not available yet. Please open the Hotels section to load the latest hotel details.
            </div>

            <%
                }
            %>
        </section>

        <footer class="footer">
            &copy; 2026 Stay Smart System. All rights reserved.
        </footer>

    </main>
</div>

</body>
</html>
```
