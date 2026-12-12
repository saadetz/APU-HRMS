<%@ page contentType="text/html" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>APU Hotel | Sign In</title>
    <link rel="stylesheet" href="<%=request.getContextPath()%>/resources/css/app.css">
    <link rel="stylesheet" href="resources/css/app.css">
</head>
<body class="auth-body">
<div class="auth-split">

    <%-- ---------- left: brand panel ---------- --%>
    <section class="auth-brand">
        <div class="auth-brand-inner">
            <p class="auth-eyebrow">Asia Pacific University</p>
            <h1 class="auth-wordmark">APU<span>Hotel</span></h1>
            <span class="auth-rule"></span>
            <p class="auth-tagline">
                Where every stay is measured<br>in moments, not nights.
            </p>
        </div>
        <p class="auth-brand-foot">Bukit Jalil &middot; Kuala Lumpur</p>
    </section>

    <%-- ---------- right: sign-in panel ---------- --%>
    <section class="auth-panel">
        <div class="auth-form-wrap">
            <p class="auth-eyebrow dark">Room Management System</p>
            <h2 class="auth-title">Sign in</h2>
            <p class="auth-sub">Please enter your credentials to continue.</p>

            <%-- JSTL: validation / authentication error from LoginServlet --%>
            <c:if test="${not empty error}">
                <div class="auth-alert" role="alert">
                    <c:out value="${error}"/>
                </div>
            </c:if>

            <form method="post"
                  action="${pageContext.request.contextPath}/login"
                  autocomplete="off">

                <label class="auth-label" for="username">Username</label>
                <input class="auth-input" type="text" id="username" name="username"
                       required autofocus
                       pattern="[A-Za-z0-9_]{4,30}"
                       title="4-30 characters: letters, digits, underscore"
                       value="<c:out value='${username}'/>"/>

                <label class="auth-label" for="password">Password</label>
                <input class="auth-input" type="password" id="password" name="password"
                       required
                       pattern="(?=.*[A-Za-z])(?=.*\d).{8,}"
                       title="Minimum 8 characters with letters and digits"/>

                <button class="auth-btn" type="submit">Sign in</button>
            </form>

            <p class="auth-foot">
                <jsp:useBean id="now" class="java.util.Date"/>
                <fmt:formatDate value="${now}" pattern="EEEE, d MMMM yyyy"/>
            </p>
        </div>
    </section>

</div>
</body>
</html>
