
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="java.util.Locale" %>

<%
    response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
    response.setHeader("Pragma", "no-cache");
    response.setDateHeader("Expires", 0);

    jakarta.servlet.http.HttpSession userSession = request.getSession(false);

    if (userSession == null || userSession.getAttribute("username") == null) {
        response.sendRedirect(request.getContextPath() + "/login.html?error=unauthorized");
        return;
    }

    List<Map<String, Object>> hotels =
        (List<Map<String, Object>>) request.getAttribute("hotels");

    if (hotels == null) {
        request.getRequestDispatcher("/hotels").forward(request, response);
        return;
    }

    String username = (String) userSession.getAttribute("username");

    String context = request.getContextPath();
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Stay Smart | Customer Dashboard</title>

    <style>
        :root {
            --navy: #0b1220;
            --navy-light: #17243b;
            --gold: #d7b56d;
            --gold-dark: #b89445;
            --ivory: #f8f5ed;
            --white: #ffffff;
            --text: #202b3c;
            --muted: #687386;
            --border: #e6e8ed;
            --green: #16804a;
            --red: #bd3434;
            --shadow: 0 12px 32px rgba(11, 18, 32, .08);
        }

        * {
            box-sizing: border-box;
        }

        html {
            scroll-behavior: smooth;
        }

        body {
            margin: 0;
            font-family: "Segoe UI", Arial, sans-serif;
            color: var(--text);
            background: #f4f5f8;
            line-height: 1.6;
        }

        a {
            color: inherit;
            text-decoration: none;
        }

        button {
            font: inherit;
        }

        .navbar {
            background: var(--navy);
            color: white;
            padding: 17px 5%;
            display: flex;
            justify-content: space-between;
            align-items: center;
            gap: 18px;
            flex-wrap: wrap;
            box-shadow: 0 4px 18px rgba(0, 0, 0, .15);
        }

        .logo {
            color: var(--gold);
            font-size: 25px;
            font-weight: 800;
            letter-spacing: 1px;
        }

        .logo small {
            display: block;
            color: #d7dce5;
            font-size: 10px;
            letter-spacing: 3px;
        }

        .user-area {
            display: flex;
            align-items: center;
            gap: 18px;
        }

        .username {
            color: #f8f5ed;
            font-size: 14px;
        }

        .logout {
            background: transparent;
            color: var(--gold);
            border: 1px solid var(--gold);
            border-radius: 8px;
            padding: 9px 17px;
            cursor: pointer;
            font-weight: 700;
        }

        .logout:hover {
            background: var(--gold);
            color: var(--navy);
        }

        .container {
            width: 92%;
            max-width: 1250px;
            margin: 32px auto;
        }

        .hero {
            position: relative;
            overflow: hidden;
            background: linear-gradient(125deg, #0b1220, #172c49);
            border: 1px solid #26364d;
            border-radius: 20px;
            padding: 44px 38px;
            margin-bottom: 28px;
            color: white;
        }

        .hero::after {
            content: "✦";
            position: absolute;
            right: 7%;
            top: 5px;
            color: rgba(215, 181, 109, .14);
            font-size: 180px;
            pointer-events: none;
        }

        .eyebrow {
            color: var(--gold);
            font-size: 12px;
            font-weight: 800;
            letter-spacing: 3px;
            text-transform: uppercase;
        }

        .hero h1 {
            position: relative;
            z-index: 1;
            max-width: 650px;
            margin: 10px 0;
            font-family: Georgia, "Times New Roman", serif;
            font-size: clamp(30px, 4vw, 46px);
            line-height: 1.2;
        }

        .hero p {
            position: relative;
            z-index: 1;
            max-width: 600px;
            color: #d6deea;
            margin-bottom: 22px;
        }

        .gold-line {
            width: 65px;
            height: 3px;
            background: var(--gold);
            margin: 18px 0;
        }

        .quick-cards {
            display: grid;
            grid-template-columns: repeat(3, minmax(0, 1fr));
            gap: 18px;
            margin-bottom: 36px;
        }

        .quick-card {
            display: block;
            min-width: 0;
            background: white;
            border: 1px solid var(--border);
            border-radius: 14px;
            padding: 23px;
            box-shadow: var(--shadow);
            transition: transform .2s, border-color .2s;
        }

        .quick-card:hover {
            transform: translateY(-4px);
            border-color: var(--gold);
        }

        .quick-icon {
            display: flex;
            align-items: center;
            justify-content: center;
            width: 46px;
            height: 46px;
            background: var(--ivory);
            border: 1px solid #eee0c0;
            border-radius: 12px;
            color: var(--gold-dark);
            font-size: 22px;
            margin-bottom: 14px;
        }

        .quick-card h3 {
            color: var(--navy);
            margin: 0 0 5px;
            font-size: 18px;
        }

        .quick-card p {
            color: var(--muted);
            margin: 0;
            font-size: 14px;
        }

        .card-arrow {
            display: block;
            margin-top: 14px;
            color: var(--gold-dark);
            font-size: 13px;
            font-weight: 800;
        }

        .section-heading {
            display: flex;
            align-items: end;
            justify-content: space-between;
            gap: 15px;
            flex-wrap: wrap;
            margin: 36px 0 20px;
        }

        .section-heading h2 {
            color: var(--navy);
            font-family: Georgia, "Times New Roman", serif;
            font-size: 30px;
            margin: 0;
        }

        .section-heading p {
            color: var(--muted);
            margin: 5px 0 0;
        }

        .hotel-grid {
            display: grid;
            grid-template-columns: 1fr;
            gap: 28px;
        }

        .hotel-card {
            overflow: hidden;
            background: white;
            border: 1px solid var(--border);
            border-radius: 17px;
            box-shadow: var(--shadow);
        }

        .hotel-image {
            width: 100%;
            height: 250px;
            background: linear-gradient(135deg, var(--navy), #314663);
            display: flex;
            justify-content: center;
            align-items: center;
            color: var(--gold);
            font-size: 23px;
            font-weight: 700;
            overflow: hidden;
        }

        .hotel-image img {
            display: block;
            width: 100%;
            height: 100%;
            object-fit: cover;
        }

        .hotel-content {
            padding: 26px;
        }

        .hotel-content h3 {
            color: var(--navy);
            font-family: Georgia, "Times New Roman", serif;
            font-size: 27px;
            margin: 0 0 8px;
        }

        .hotel-meta {
            display: flex;
            gap: 10px 20px;
            flex-wrap: wrap;
            color: var(--muted);
            font-size: 14px;
        }

        .hotel-description {
            color: #606c7d;
            margin: 15px 0 24px;
        }

        .rooms-title {
            color: var(--navy);
            font-size: 20px;
            margin: 0 0 16px;
            padding-top: 20px;
            border-top: 1px solid var(--border);
        }

        .room-grid {
            display: grid;
            grid-template-columns: repeat(3, minmax(0, 1fr));
            gap: 17px;
        }

        .room-card {
            min-width: 0;
            overflow: hidden;
            border: 1px solid var(--border);
            border-radius: 12px;
            background: #fff;
            transition: transform .2s, box-shadow .2s;
        }

        .room-card:hover {
            transform: translateY(-3px);
            box-shadow: 0 9px 22px rgba(11, 18, 32, .08);
        }

        .room-image {
            height: 155px;
            background: var(--ivory);
            display: flex;
            align-items: center;
            justify-content: center;
            color: var(--gold-dark);
            font-weight: 700;
            overflow: hidden;
        }

        .room-image img {
            display: block;
            width: 100%;
            height: 100%;
            object-fit: cover;
        }

        .room-content {
            padding: 17px;
        }

        .room-content h4 {
            color: var(--navy);
            font-size: 18px;
            margin: 0 0 8px;
        }

        .room-info {
            color: var(--muted);
            font-size: 14px;
            margin: 6px 0;
            overflow-wrap: anywhere;
        }

        .price {
            color: var(--gold-dark);
            font-size: 19px;
            font-weight: 800;
            margin: 13px 0;
        }

        .availability {
            display: inline-block;
            font-size: 12px;
            font-weight: 800;
            padding: 5px 9px;
            border-radius: 20px;
        }

        .available {
            color: var(--green);
            background: #e7f6ed;
        }

        .not-available {
            color: var(--red);
            background: #fceaea;
        }

        .book-btn {
            width: 100%;
            margin-top: 13px;
            padding: 12px 14px;
            border: 1px solid var(--gold);
            border-radius: 8px;
            background: var(--gold);
            color: var(--navy);
            font-weight: 800;
            cursor: pointer;
            transition: background .2s;
        }

        .book-btn:hover:not(:disabled) {
            background: var(--gold-dark);
        }

        .book-btn:disabled {
            background: #eceef2;
            border-color: #eceef2;
            color: #7d8592;
            cursor: not-allowed;
        }

        .no-rooms,
        .no-hotels {
            background: white;
            padding: 35px 20px;
            border: 1px dashed #d5d9e1;
            border-radius: 12px;
            color: var(--muted);
            text-align: center;
        }

        .no-hotels h3 {
            color: var(--navy);
            margin-bottom: 8px;
        }

        .footer {
            background: var(--navy);
            color: #cbd5e1;
            text-align: center;
            margin-top: 48px;
            padding: 24px 15px;
            font-size: 13px;
        }

        .footer span {
            color: var(--gold);
        }

        @media (max-width: 900px) {
            .room-grid {
                grid-template-columns: repeat(2, minmax(0, 1fr));
            }

            .quick-cards {
                grid-template-columns: repeat(2, minmax(0, 1fr));
            }
        }

        @media (max-width: 600px) {
            .navbar {
                padding: 16px 5%;
            }

            .logo {
                font-size: 21px;
            }

            .user-area {
                width: 100%;
                justify-content: space-between;
            }

            .container {
                width: 94%;
                margin: 22px auto;
            }

            .hero {
                padding: 30px 22px;
            }

            .hero::after {
                font-size: 110px;
                right: 2%;
            }

            .quick-cards,
            .room-grid {
                grid-template-columns: 1fr;
            }

            .hotel-content {
                padding: 19px;
            }

            .hotel-image {
                height: 205px;
            }

            .room-image {
                height: 190px;
            }

            .section-heading h2 {
                font-size: 26px;
            }
        }
    </style>
</head>

<body>

<header class="navbar">
    <a href="<%= context %>/hotels" class="logo">
        STAY SMART
        <small>YOUR STAY, ELEVATED</small>
    </a>

    <div class="user-area">
        <span class="username">Welcome, <%= username %></span>
        <form action="<%= context %>/logout" method="get">
            <button type="submit" class="logout">Logout</button>
        </form>
    </div>
</header>

<main class="container">

    <section class="hero">
        <div class="eyebrow">Discover exceptional stays</div>
        <div class="gold-line"></div>
        <h1>Find your perfect hotel.</h1>
        <p>
            Explore comfortable rooms, discover your next destination,
            and make your stay memorable with Stay Smart.
        </p>
    </section>

    <section class="quick-cards">

        <a href="#available-hotels" class="quick-card">
            <div class="quick-icon">&#127968;</div>
            <h3>Explore Hotels</h3>
            <p>Discover hotels and available room options.</p>
            <span class="card-arrow">EXPLORE HOTELS &rarr;</span>
        </a>

        <a href="<%= context %>/myBookings" class="quick-card">
            <div class="quick-icon">&#128197;</div>
            <h3>My Bookings</h3>
            <p>View and manage your hotel reservations.</p>
            <span class="card-arrow">VIEW BOOKINGS &rarr;</span>
        </a>

        <a href="<%= context %>/payments" class="quick-card">
            <div class="quick-icon">&#128179;</div>
            <h3>Payments</h3>
            <p>Review your payment history and status.</p>
            <span class="card-arrow">VIEW PAYMENTS &rarr;</span>
        </a>

    </section>

    <section id="available-hotels">

        <div class="section-heading">
            <div>
                <h2>Available Hotels</h2>
                <p>Find the right room for your next stay.</p>
            </div>
        </div>

        <div class="hotel-grid">

<%
    if (hotels != null && !hotels.isEmpty()) {
        for (Map<String, Object> hotel : hotels) {

            int hotelId = ((Number) hotel.get("hotel_id")).intValue();

            String hotelName = (String) hotel.get("hotel_name");
            String location = (String) hotel.get("location");
            String contact = (String) hotel.get("contact");
            String photo = (String) hotel.get("hotel_photo");

            List<Map<String, Object>> rooms =
                (List<Map<String, Object>>) hotel.get("rooms");
%>

            <article class="hotel-card">

                <% if (photo != null && !photo.trim().isEmpty()) { %>
                    <div class="hotel-image">
                        <img
                            src="<%= context %>/<%= photo %>"
                            alt="Hotel photo"
                            onerror="this.style.display='none';">
                    </div>
                <% } else { %>
                    <div class="hotel-image">
                        &#127968;&nbsp; <%= hotelName %>
                    </div>
                <% } %>

                <div class="hotel-content">

                    <h3><%= hotelName %></h3>

                    <div class="hotel-meta">
                        <span>&#128205; <%= location %></span>
                        <span>&#128222; <%= contact %></span>
                    </div>

                    <p class="hotel-description">
                        Comfortable rooms with modern facilities
                        and excellent hospitality.
                    </p>

                    <h4 class="rooms-title">Room Options</h4>

                    <% if (rooms != null && !rooms.isEmpty()) { %>

                        <div class="room-grid">

<%
                        for (Map<String, Object> room : rooms) {

                            int roomId =
                                ((Number) room.get("room_id")).intValue();

                            String roomNumber =
                                String.valueOf(room.get("room_number"));

                            String roomType =
                                String.valueOf(room.get("room_type"));

                            double price =
                                ((Number) room.get("price")).doubleValue();

                            int availability =
                                ((Number) room.get("availability")).intValue();

                            String roomPhoto = (String) room.get("photo");
%>

                            <article class="room-card">

                                <% if (roomPhoto != null &&
                                       !roomPhoto.trim().isEmpty()) { %>
                                    <div class="room-image">
                                        <img
                                            src="<%= context %>/<%= roomPhoto %>"
                                            alt="Room photo"
                                            onerror="this.style.display='none';">
                                    </div>
                                <% } else { %>
                                    <div class="room-image">
                                        &#128719;&nbsp; Room <%= roomNumber %>
                                    </div>
                                <% } %>

                                <div class="room-content">

                                    <h4>Room <%= roomNumber %></h4>

                                    <p class="room-info">
                                        Type: <%= roomType %>
                                    </p>

                                    <p class="price">
                                        &#8377; <%= String.format(Locale.US, "%,.2f", price) %>
                                        <span style="font-size:12px;font-weight:500;color:#687386;">
                                            / night
                                        </span>
                                    </p>

                                    <% if (availability == 1) { %>

                                        <span class="availability available">
                                            &#9679; Available
                                        </span>

                                        <button
                                            class="book-btn"
                                            type="button"
                                            onclick="bookRoom(<%= roomId %>)">
                                            Book Now
                                        </button>

                                    <% } else { %>

                                        <span class="availability not-available">
                                            &#9679; Not Available
                                        </span>

                                        <button
                                            class="book-btn"
                                            type="button"
                                            disabled>
                                            Not Available
                                        </button>

                                    <% } %>

                                </div>
                            </article>

<%
                        }
%>

                        </div>

                    <% } else { %>

                        <div class="no-rooms">
                            No rooms have been added for this hotel yet.
                        </div>

                    <% } %>

                </div>
            </article>

<%
        }
    } else {
%>

            <div class="no-hotels">
                <h3>No Hotels Available</h3>
                <p>No hotels have been added yet. Please check again later.</p>
            </div>

<%
    }
%>

        </div>
    </section>

</main>

<footer class="footer">
    &copy; 2026 <span>Stay Smart System</span>. All Rights Reserved.
</footer>

<script>
    function bookRoom(roomId) {
        window.location.href =
            "<%= context %>/bookRoom?room_id=" + encodeURIComponent(roomId);
    }

    window.addEventListener("pageshow", function(event) {
        if (event.persisted || (window.performance && window.performance.navigation.type === 2)) {
            window.location.reload();
        }
    });
</script>

</body>
</html>
