<%@ page contentType="text/html" pageEncoding="UTF-8" isELIgnored="false" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>APU Hotel | Access Denied</title>
    <link rel="stylesheet" href="<%=request.getContextPath()%>/resources/css/app.css">
    <link rel="stylesheet" href="resources/css/app.css">
</head>
<body class="auth-body">
<div class="auth-split">
    <section class="auth-brand">
        <div class="auth-brand-inner">
            <h1 class="auth-wordmark">APU<span>Hotel</span></h1>
        </div>
    </section>
    <section class="auth-panel">
        <div class="auth-form-wrap">
            <p class="auth-eyebrow dark">Error</p>
            <p class="auth-code">403</p>
            <h2 class="auth-title">Access denied</h2>
            <p class="auth-sub">
                Your account is not authorised to view that page.
            </p>
            <p style="margin-top:34px">
                <a class="auth-link"
                   href="${pageContext.request.contextPath}/logout">Return to sign in</a>
            </p>
        </div>
    </section>
</div>
</body>
</html>
