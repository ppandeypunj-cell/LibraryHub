
// ================= CSRF TOKEN HANDLING =================

const originalFetch = window.fetch.bind(window);

function getCsrfToken() {
    const cookie = document.cookie
        .split("; ")
        .find(row => row.startsWith("XSRF-TOKEN="));

    return cookie
        ? decodeURIComponent(cookie.split("=")[1])
        : null;
}

async function secureFetch(url, options = {}) {

    const method = (options.method || "GET").toUpperCase();

    const requestUrl = new URL(url, window.location.origin);

    const safeMethods = ["GET", "HEAD", "OPTIONS", "TRACE"];

    if (
        requestUrl.origin === window.location.origin &&
        !safeMethods.includes(method)
    ) {

        let token = getCsrfToken();

        if (!token) {
            await originalFetch("/admin-login.html", {
                credentials: "same-origin"
            });

            token = getCsrfToken();
        }

        if (!token) {
            throw new Error("CSRF token not found!");
        }

        options.headers = new Headers(options.headers);

        options.headers.set("X-XSRF-TOKEN", token);
    }

    return originalFetch(url, options);
}

window.fetch = secureFetch;
console.log("Library Management System Loaded!");

// Show Date
function showDate() {
    const today = new Date();
    console.log("Today's Date: " + today.toDateString());
}
showDate();

function showMessage(section) {
    alert("Welcome to " + section + " Section!");
}

// ================= BOOK FUNCTIONALITY =================

// Load books from MySQL
async function loadBooks() {
    const table = document.getElementById("bookTable");
    if (!table) return;

    try {
        const response = await fetch("/api/books");

        if (!response.ok) {
            throw new Error("Unable to load books");
        }

        const books = await response.json();

        table.innerHTML = "";

        books.forEach(book => {
            const row = table.insertRow();

            row.insertCell(0).textContent = book.bookId;
            row.insertCell(1).textContent = book.bookName;
            row.insertCell(2).textContent = book.authorName;
            row.insertCell(3).textContent =
                book.available ? "Available" : "Issued";
            const actionCell = row.insertCell(4);

            actionCell.innerHTML = `
    <button onclick="editBook(${book.bookId})">Edit</button>
    <button onclick="deleteBook(${book.bookId})">Delete</button>
`;
        });

    } catch (error) {
        console.error("Error loading books:", error);
    }
}

// Add Book to MySQL
const bookForm = document.getElementById("bookForm");

if (bookForm) {
    bookForm.addEventListener("submit", async function(event) {
        event.preventDefault();

        const book = {
            bookId: Number(document.getElementById("bookId").value),
            bookName: document.getElementById("bookName").value.trim(),
            authorName: document.getElementById("authorName").value.trim()
        };

        if (!book.bookId || !book.bookName || !book.authorName) {
            alert("Please enter valid book details!");
            return;
        }

        try {
            const response = await fetch("/api/books", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(book)
            });

            const result = await response.text();
            alert(result);

            if (response.ok && result === "Book added successfully!") {
                bookForm.reset();
                loadBooks();
            }

        } catch (error) {
            console.error("Error adding book:", error);
            alert("Unable to add book!");
        }
    });
}

// Search Book
function searchBook() {
    const searchValue = document.getElementById("searchBook")
        .value.trim().toLowerCase();

    const rows = document.querySelectorAll("#bookTable tr");

    if (!searchValue) {
        alert("Please enter Book ID or Book Name!");
        return;
    }

    let found = false;

    rows.forEach((row, index) => {
        if (index === 0) return;

        const id = row.cells[0].textContent.toLowerCase();
        const name = row.cells[1].textContent.toLowerCase();

        if (id.includes(searchValue) || name.includes(searchValue)) {
            row.style.display = "";
            found = true;
        } else {
            row.style.display = "none";
        }
    });

    if (!found) alert("Book not found!");
}

// Show All Books
function showAllBooks() {
    document.querySelectorAll("#bookTable tr").forEach(row => {
        row.style.display = "";
    });

    const searchInput = document.getElementById("searchBook");
    if (searchInput) searchInput.value = "";
}

// ================= STUDENT FUNCTIONALITY =================

const studentForm = document.getElementById("studentForm");

if (studentForm) {
    studentForm.addEventListener("submit", async function(event) {
        event.preventDefault();

        const studentId = Number(document.getElementById("studentId").value);
        const studentName = document.getElementById("studentName").value.trim();
        const email = document.getElementById("studentEmail").value.trim();
        const phone = document.getElementById("studentPhone").value.trim();

        if (!studentId || !studentName || !email ||
            !/^[0-9]{10}$/.test(phone)) {
            alert("Please enter valid student details!");
            return;
        }

        try {
            const response = await fetch("/api/students", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    studentId: studentId,
                    studentName: studentName,
                    email: email,
                    phone: phone
                })
            });

            const result = await response.text();

            alert(result);

            if (result === "Student added successfully!") {
                studentForm.reset();
                loadStudents();
            }

        } catch (error) {
            console.error("Error adding student:", error);
            alert("Error adding student!");
        }
    });
}


// EDIT STUDENT
async function editStudent(id) {

    const studentName = prompt("Enter updated student name:");
    if (studentName === null || !studentName.trim()) return;

    const email = prompt("Enter updated email:");
    if (email === null || !email.trim()) return;

    const phone = prompt("Enter updated phone:");
    if (phone === null || !/^[0-9]{10}$/.test(phone.trim())) {
        alert("Please enter a valid 10-digit phone number!");
        return;
    }

    try {
        const response = await fetch(`/api/students/${id}`, {
            method: "PUT",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                studentName: studentName.trim(),
                email: email.trim(),
                phone: phone.trim()
            })
        });

        const result = await response.text();
        alert(result);

        if (response.ok) {
            loadStudents();
        }

    } catch (error) {
        console.error(error);
        alert("Error updating student!");
    }
}


// DELETE STUDENT
async function deleteStudent(id) {

    if (!confirm("Are you sure you want to delete this student?")) {
        return;
    }

    try {
        const response = await fetch(`/api/students/${id}`, {
            method: "DELETE"
        });

        const result = await response.text();
        alert(result);

        if (response.ok) {
            loadStudents();
        }

    } catch (error) {
        console.error(error);
        alert("Error deleting student!");
    }
}


// SEARCH STUDENT
async function searchStudent() {

    const input = document.getElementById("searchStudent");
    const searchValue = input.value.trim().toLowerCase();

    if (!searchValue) {
        alert("Please enter Student ID or Student Name!");
        return;
    }

    await loadStudents();

    const rows = document.querySelectorAll("#studentTable tr");
    let found = false;

    rows.forEach(row => {

        const id = row.cells[0].textContent.toLowerCase();
        const name = row.cells[1].textContent.toLowerCase();

        if (id.includes(searchValue) || name.includes(searchValue)) {
            row.style.display = "";
            found = true;
        } else {
            row.style.display = "none";
        }
    });

    if (!found) {
        alert("Student not found!");
    }
}


// SHOW ALL STUDENTS
function showAllStudents() {

    loadStudents();

    const input = document.getElementById("searchStudent");
    if (input) {
        input.value = "";
    }
}
// ================= ISSUE BOOK FUNCTIONALITY =================

const issueForm = document.getElementById("issueForm");

if (issueForm) {
    issueForm.addEventListener("submit", async function(event) {
        event.preventDefault();

        const studentId = Number(
            document.getElementById("issueStudentId").value
        );

        const bookId = Number(
            document.getElementById("issueBookId").value
        );

        if (studentId <= 0 || bookId <= 0) {
            alert("Please enter valid Student ID and Book ID!");
            return;
        }

        try {
            const response = await fetch("/api/issue-records/issue", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    studentId: studentId,
                    bookId: bookId
                })
            });

            const result = await response.text();

            alert(result);

            await loadIssueRecords();
            issueForm.reset();

        } catch (error) {
            console.error("Error issuing book:", error);
            alert("Error issuing book!");
        }
    });
}


// ================= DISPLAY ISSUE RECORDS =================

async function loadIssueRecords() {

    const table = document.getElementById("issueTable");

    if (!table) return;

    try {
        const response = await fetch("/api/issue-records");

        if (!response.ok) {
            throw new Error("Unable to load issue records");
        }

        const records = await response.json();

        table.innerHTML = "";

        records.forEach(record => {

            const row = table.insertRow();

            row.insertCell(0).textContent = record.recordId;
            row.insertCell(1).textContent = record.studentId;
            row.insertCell(2).textContent = record.bookId;
            row.insertCell(3).textContent = record.issueDate;
            row.insertCell(4).textContent = record.dueDate || "-";
            row.insertCell(5).textContent = record.returnDate;
            row.insertCell(6).textContent = "₹" + (record.fineAmount || 0);
            row.insertCell(7).textContent = record.fineStatus || "NOT_REQUIRED";
            row.insertCell(8).textContent = record.status;
            const actionCell = row.insertCell(9);

            if (record.fineStatus === "PENDING" && record.returnDate) {
                actionCell.innerHTML =
                    `<button onclick="payFine(${record.recordId})">Pay Fine</button>`;
            } else if (record.fineStatus === "PAID") {
                actionCell.textContent = "Paid";
            } else {
                actionCell.textContent = "-";
            }

        });

    } catch (error) {
        console.error("Error loading issue records:", error);
    }
}
// ================= PAY FINE =================

async function payFine(recordId) {

    try {
        const response = await fetch(
            `/api/razorpay/create-fine-order/${recordId}`,
            {
                method: "POST"
            }
        );

        const order = await response.json();

        if (order.error) {
            alert(order.error);
            return;
        }

        const options = {
            key: order.keyId,
            amount: order.amount,
            currency: order.currency,
            name: "Library Management System",
            description: "Fine Payment",
            order_id: order.orderId,

            handler: async function (payment) {

                const verifyResponse = await fetch(
                    "/api/razorpay/verify-fine-payment",
                    {
                        method: "POST",
                        headers: {
                            "Content-Type": "application/json"
                        },
                        body: JSON.stringify({
                            recordId: recordId,
                            orderId: payment.razorpay_order_id,
                            paymentId: payment.razorpay_payment_id,
                            signature: payment.razorpay_signature
                        })
                    }
                );

                const result = await verifyResponse.json();

                if (result.success) {
                    alert("Fine payment successful!");
                    loadIssueRecords();
                } else {
                    alert(result.message || "Payment verification failed!");
                }
            }
        };

        const razorpay = new Razorpay(options);

        razorpay.on("payment.failed", function (response) {
            alert("Payment failed: " + response.error.description);
        });

        razorpay.open();

    } catch (error) {
        console.error("Fine payment error:", error);
        alert("Something went wrong!");
    }
}


// ================= RETURN BOOK =================

const returnForm = document.getElementById("returnForm");

if (returnForm) {

    returnForm.addEventListener("submit", async function(event) {

        event.preventDefault();

        const bookId = Number(
            document.getElementById("returnBookId").value
        );

        if (bookId <= 0) {
            alert("Please enter a valid Book ID!");
            return;
        }

        try {
            const response = await fetch(
                `/api/issue-records/return/${bookId}`,
                {
                    method: "PUT"
                }
            );

            const result = await response.text();

            alert(result);

            await loadIssueRecords();
            returnForm.reset();

        } catch (error) {
            console.error("Error returning book:", error);
            alert("Error returning book!");
        }

    });
}
// Load database records when page opens
loadIssueRecords();

// ================= PAGE INITIALIZATION =================

// Load books when the Books page opens
loadBooks();
async function editBook(id) {
    const newName = prompt("Enter new book name:");
    if (!newName) return;

    const newAuthor = prompt("Enter new author name:");
    if (!newAuthor) return;

    try {
        const response = await fetch(`/api/books/${id}`, {
            method: "PUT",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                bookName: newName,
                authorName: newAuthor
            })
        });

        const result = await response.text();
        alert(result);

        loadBooks();

    } catch (error) {
        console.error("Error updating book:", error);
    }
}
async function deleteBook(id) {

    const confirmDelete = confirm("Are you sure you want to delete this book?");

    if (!confirmDelete) return;

    try {
        const response = await fetch(`/api/books/${id}`, {
            method: "DELETE"
        });

        const result = await response.text();

        alert(result);

        loadBooks();

    } catch (error) {
        console.error("Error deleting book:", error);
    }
}
async function loadStudents() {

    const table = document.getElementById("studentTable");

    if (!table) return;

    try {
        const response = await fetch("/api/students");

        if (!response.ok) {
            throw new Error("Unable to load students");
        }

        const students = await response.json();

        table.innerHTML = "";

        students.forEach(student => {

            const row = table.insertRow();

            row.insertCell(0).textContent = student.studentId;
            row.insertCell(1).textContent = student.studentName;
            row.insertCell(2).textContent = student.email;
            row.insertCell(3).textContent = student.phone;

            const actionCell = row.insertCell(4);

            actionCell.innerHTML = `
                <button onclick="editStudent(${student.studentId})">Edit</button>
                <button onclick="deleteStudent(${student.studentId})">Delete</button>
            `;
        });

    } catch (error) {
        console.error("Error loading students:", error);
    }

}
loadStudents();

// DASHBOARD DATA
// DASHBOARD DATA
async function loadDashboard() {

    // Run dashboard code only on dashboard page
    if (!document.getElementById("totalBooks")) {
        return;
    }

    try {        const [booksResponse, studentsResponse, issueResponse] =
            await Promise.all([
                fetch("/api/books"),
                fetch("/api/students"),
                fetch("/api/issue-records")
            ]);

        const books = await booksResponse.json();
        const students = await studentsResponse.json();
        const records = await issueResponse.json();
        const statsResponse = await fetch("/api/razorpay/dashboard-stats");
        const stats = await statsResponse.json();

        document.getElementById("pendingFine").textContent =
            "₹" + stats.pendingFine;

        document.getElementById("fineCollected").textContent =
            "₹" + stats.fineCollected;

        document.getElementById("activeSubscriptions").textContent =
            stats.activeSubscriptions;

        document.getElementById("subscriptionRevenue").textContent =
            "₹" + stats.subscriptionRevenue;

        document.getElementById("totalBooks").textContent = books.length;
        document.getElementById("totalStudents").textContent = students.length;

        document.getElementById("issuedBooks").textContent =
            records.filter(record => record.status === "Issued").length;

        document.getElementById("returnedBooks").textContent =
            records.filter(record => record.status === "Returned").length;

    } catch (error) {
        console.error("Dashboard Error:", error);
    }
}

loadDashboard();
loadRecentPayments();
loadRecentActivities();

// ================= SUBSCRIPTION FUNCTIONALITY =================

// ADD SUBSCRIPTION
const subscriptionForm =
    document.getElementById("subscriptionForm");

if (subscriptionForm) {

    subscriptionForm.addEventListener("submit", async function(event) {

        event.preventDefault();

        const studentId = Number(
            document.getElementById("studentId").value
        );

        const planName =
            document.getElementById("planName").value;

        if (studentId <= 0 || !planName) {
            alert("Please enter valid subscription details!");
            return;
        }

        try {

            const response = await fetch("/api/subscriptions/add", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    studentId: studentId,
                    planName: planName
                })
            });

            const result = await response.text();

            document.getElementById("subscriptionMessage")
                .textContent = result;

            if (response.ok &&
                result === "Subscription added successfully! Payment pending.") {

                subscriptionForm.reset();
                loadSubscriptions();
            }

        } catch (error) {

            console.error("Subscription Error:", error);
            alert("Unable to add subscription!");

        }

    });

}
// LOAD ALL SUBSCRIPTIONS
async function loadSubscriptions() {

    const table = document.getElementById("subscriptionTable");

    if (!table) return;

    try {

        const response = await fetch("/api/subscriptions");

        if (!response.ok) {
            throw new Error("Unable to load subscriptions");
        }

        const subscriptions = await response.json();

        table.innerHTML = "";

        subscriptions.forEach(subscription => {

            const row = table.insertRow();

            row.insertCell(0).textContent = subscription.subscriptionId;
            row.insertCell(1).textContent = subscription.studentId;
            row.insertCell(2).textContent = subscription.studentName;
            row.insertCell(3).textContent = subscription.planName;
            row.insertCell(4).textContent = "₹" + subscription.amount;
            row.insertCell(5).textContent = subscription.startDate;
            row.insertCell(6).textContent = subscription.endDate;
            row.insertCell(7).textContent = subscription.paymentStatus;
            row.insertCell(8).textContent =
                subscription.paymentDate || "Not Paid";

            const actionCell = row.insertCell(9);

            if (subscription.paymentStatus === "UNPAID") {

                actionCell.innerHTML = `
                    <button onclick="paySubscription(${subscription.subscriptionId})">
                        Pay Now
                    </button>
                `;

            } else {

                actionCell.textContent = "Paid";

            }

        });

    } catch (error) {

        console.error("Error loading subscriptions:", error);
        alert("Unable to load subscriptions!");

    }
}
// ================= PAY SUBSCRIPTION =================

async function paySubscription(subscriptionId) {

    try {
        // Step 1: Create Razorpay Order
        const response = await fetch(
            `/api/razorpay/create-order/${subscriptionId}`,
            { method: "POST" }
        );

        const order = await response.json();

        if (!response.ok || order.error) {
            alert(order.error || "Unable to create payment order!");
            return;
        }

        // Step 2: Open Razorpay Checkout
        const options = {
            key: order.keyId,
            amount: order.amount,
            currency: order.currency,
            name: "Library Management System",
            description: "Library Subscription Payment",
            order_id: order.orderId,

            handler: async function (paymentResponse) {

                // Step 3: Verify Payment on Backend
                try {
                    const verifyResponse = await fetch(
                        "/api/razorpay/verify-payment",
                        {
                            method: "POST",
                            headers: {
                                "Content-Type": "application/json"
                            },
                            body: JSON.stringify({
                                subscriptionId: subscriptionId,
                                orderId: paymentResponse.razorpay_order_id,
                                paymentId: paymentResponse.razorpay_payment_id,
                                signature: paymentResponse.razorpay_signature
                            })
                        }
                    );

                    const result = await verifyResponse.json();

                    if (verifyResponse.ok && result.success) {
                        alert("Payment Successful!");
                        loadSubscriptions();
                    } else {
                        alert(result.message || "Payment verification failed!");
                    }

                } catch (error) {
                    alert("Payment verification error!");
                    console.error(error);
                }
            },

            modal: {
                ondismiss: function () {
                    console.log("Payment window closed.");
                }
            },

            theme: {
                color: "#172554"
            }
        };

        const razorpay = new Razorpay(options);

        razorpay.on("payment.failed", function (response) {
            alert("Payment Failed: " +
                response.error.description);
        });

        razorpay.open();

    } catch (error) {
        console.error(error);
        alert("Unable to connect to Razorpay!");
    }
}

// LOAD SUBSCRIPTIONS WHEN PAGE OPENS
loadSubscriptions();
function loadFinePaymentHistory() {

    fetch("/api/razorpay/fine-payments")
        .then(response => response.json())
        .then(payments => {

            const table = document.getElementById("finePaymentTable");

            if (!table) return;

            table.innerHTML = "";

            if (payments.length === 0) {
                table.innerHTML =
                    '<tr><td colspan="6">No payment history found.</td></tr>';
                return;
            }

            payments.forEach(payment => {

                const row = table.insertRow();

                row.insertCell(0).textContent = payment.paymentId;
                row.insertCell(1).textContent = payment.recordId;
                row.insertCell(2).textContent = "₹" + payment.amount;
                row.insertCell(3).textContent =
                    new Date(payment.paymentDate).toLocaleString("en-IN");

                row.insertCell(4).textContent = payment.paymentMethod;
                row.insertCell(5).textContent = payment.razorpayPaymentId;

            });

        })
        .catch(error => {
            console.error("Error loading fine payment history:", error);
        });
}

document.addEventListener("DOMContentLoaded", loadFinePaymentHistory);

function loadSubscriptionPaymentHistory() {

    fetch("/api/razorpay/subscription-payments")
        .then(response => response.json())
        .then(payments => {

            const table = document.getElementById("subscriptionPaymentTable");

            if (!table) return;

            table.innerHTML = "";

            if (payments.length === 0) {
                table.innerHTML =
                    '<tr><td colspan="9">No subscription payments found.</td></tr>';
                return;
            }

            payments.forEach(payment => {

                const row = table.insertRow();

                row.insertCell(0).textContent = payment.subscriptionId;
                row.insertCell(1).textContent = payment.studentId;
                row.insertCell(2).textContent = payment.planName;
                row.insertCell(3).textContent = "₹" + payment.amount;
                row.insertCell(4).textContent = payment.startDate;
                row.insertCell(5).textContent = payment.endDate;
                row.insertCell(6).textContent = payment.paymentStatus;
                row.insertCell(7).textContent = payment.paymentDate;
                row.insertCell(8).textContent = payment.razorpayPaymentId || "-";

            });

        })
        .catch(error => {
            console.error("Error loading subscription payment history:", error);
        });
}

document.addEventListener("DOMContentLoaded", loadSubscriptionPaymentHistory);
// LOAD RECENT PAYMENTS
function loadRecentPayments() {

    fetch("/api/razorpay/recent-payments")
        .then(response => response.json())
        .then(payments => {

            const table = document.getElementById("recentPaymentsTable");

            if (!table) return;

            table.innerHTML = "";

            if (payments.length === 0) {
                table.innerHTML = `
                    <tr>
                        <td colspan="6">No payments found</td>
                    </tr>
                `;
                return;
            }

            payments.forEach(payment => {

                const row = document.createElement("tr");

                row.innerHTML = `
                    <td>${payment.paymentId}</td>
                    <td>${payment.studentId}</td>
                    <td>${payment.paymentType}</td>
                    <td>₹${payment.amount}</td>
                    <td>${new Date(payment.paymentDate).toLocaleDateString("en-IN")}</td>
                    <td>${payment.paymentStatus}</td>
                `;

                table.appendChild(row);
            });

        })
        .catch(error => {
            console.error("Error loading recent payments:", error);
        });
}
// LOAD RECENT ACTIVITIES
function loadRecentActivities() {

    fetch("/api/activities")
        .then(response => response.json())
        .then(activities => {

            const container = document.getElementById("recentActivitiesList");

            if (!container) return;

            container.innerHTML = "";

            if (activities.length === 0) {
                container.innerHTML = "<p>No recent activities found.</p>";
                return;
            }

            activities.forEach(activity => {

                const item = document.createElement("div");
                item.className = "activity-item";

                let icon = "📌";

                if (activity.activityType === "Book Issued") icon = "📚";
                else if (activity.activityType === "Book Returned") icon = "↩️";
                else if (activity.activityType === "Fine Paid") icon = "💰";
                else if (activity.activityType === "Subscription Purchased") icon = "💳";

                item.innerHTML = `
                    <div class="activity-icon">${icon}</div>
                    <div class="activity-details">
                        <h3>${activity.activityType}</h3>
                        <p>${activity.description}</p>
                        <small>${new Date(activity.activityDate).toLocaleDateString("en-IN")}</small>
                    </div>
                    <div class="activity-amount">
                        ${activity.amount !== null ? "₹" + activity.amount : ""}
                    </div>
                `;

                container.appendChild(item);
            });

        })
        .catch(error => {
            console.error("Error loading recent activities:", error);
        });
}