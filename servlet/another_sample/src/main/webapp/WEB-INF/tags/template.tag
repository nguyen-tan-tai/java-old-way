<%@tag description="Template Tag" pageEncoding="UTF-8"%>
<%@attribute name="header" fragment="true"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Demo</title>
<link rel="stylesheet" href="static/index.css">
</head>
<body>
    <div>
        <header>
            <jsp:invoke fragment="header" />
        </header>
        <div id="body">
            <jsp:doBody />
        </div>
        <footer>
            <%
            out.print("Copyright &copy; " + java.time.LocalDate.now().getYear() + " www.example.com. All rights reserved.");
            %>
        </footer>
    </div>
    <script src="static/index.js"></script>
</body>
</html>
