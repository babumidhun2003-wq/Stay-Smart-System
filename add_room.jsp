<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Add Room - Stay Smart</title>

    <style>
        * {
            box-sizing: border-box;
            font-family: Arial, sans-serif;
        }

        body {
            margin: 0;
            min-height: 100vh;
            background: linear-gradient(135deg, #e3f2fd, #bbdefb);
            display: flex;
            justify-content: center;
            align-items: center;
        }

        .container {
            width: 500px;
            background: white;
            padding: 35px;
            border-radius: 18px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.25);
        }

        h1 {
            text-align: center;
            color: #0f4c81;
            margin-bottom: 25px;
        }

        label {
            display: block;
            margin-top: 15px;
            margin-bottom: 6px;
            font-weight: bold;
            color: #333;
        }

        input,
        select {
            width: 100%;
            box-sizing: border-box;
            padding: 12px;
            margin-bottom: 12px;
            border: 1px solid #ccc;
            border-radius: 8px;
            font-size: 15px;
        }

        input:focus,
        select:focus {
            outline: none;
            border-color: #1976d2;
        }

        button {
            width: 100%;
            margin-top: 25px;
            padding: 13px;
            border: none;
            border-radius: 8px;
            background: #1976d2;
            color: white;
            font-size: 17px;
            font-weight: bold;
            cursor: pointer;
        }

        button:hover {
            background: #0f4c81;
        }

        .back {
            display: block;
            text-align: center;
            margin-top: 18px;
            color: #1976d2;
            text-decoration: none;
        }
    </style>
</head>

<body>

<div class="container">

    <h1>&#127976; Add Room</h1>

    <form action="addRoom" method="post" enctype="multipart/form-data">

        <label for="hotel_id">Select Hotel</label>

        <select id="hotel_id" name="hotel_id" required>

            <option value="">-- Select Hotel --</option>
            <%= request.getAttribute("hotelOptions") %>
        </select>

        <label for="room_number">Room Number</label>

        <input
            type="text"
            id="room_number"
            name="room_number"
            placeholder="Example: 101"
            required
        >

        <label for="type">Room Type</label>

        <select id="type" name="type" required>

            <option value="">-- Select Room Type --</option>
            <option value="Standard">Standard</option>
            <option value="Deluxe">Deluxe</option>
            <option value="Premium">Premium</option>
            <option value="Executive">Executive</option>
            <option value="Suite">Suite</option>

        </select>

        <label for="price">Price per Night</label>

        <input
            type="number"
            id="price"
            name="price"
            step="0.01"
            min="0"
            placeholder="Example: 2500"
            required
        >

        <label for="availability">Availability</label>

        <select name="availability" required>
    <option value="">-- Select Availability --</option>
    <option value="1">Available</option>
    <option value="0">Not Available</option>
</select>
        <label for="photo">Room Photo</label>

        <input
            type="file"
            id="photo"
            name="photo"
            accept="image/*"
            required
        >

        <button type="submit">
            Add Room
        </button>

    </form>

    <a href="admin_dashboard.html" class="back">
        &#8592; Back to Admin Dashboard
    </a>

</div>

</body>
</html>






