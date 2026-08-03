<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="t" tagdir="/WEB-INF/tags"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%@ taglib prefix="fn" uri="jakarta.tags.functions"%>
<t:template>
    <jsp:attribute name="header">
        <h1>Product list</h1>
        <a href="/demo_servlets/home">Back to home</a>
    </jsp:attribute>
    <jsp:body>
        <div class="product-list">
            <c:forEach var="p" items="${products}">
                <div class="product">
                    <h2>${p.name} - ${p.code}</h2>
                    <p class="product-desc">${p.desc}</p>
                    <div class="product-stock-order">
                        <span>stock: ${p.stock}</span>
                        <input type="number" />
                        <button>Order</button>
                    </div>
                </div>
            </c:forEach>
        </div>
    </jsp:body>
</t:template>
