import { useEffect, useState } from "react";
import { Link, Navigate, Route, Routes, useNavigate } from "react-router-dom";
import axios from "axios";

const api = axios.create({
  baseURL: "http://localhost:8081/api",
  headers: { "Content-Type": "application/json" },
});

function App() {
  const [user, setUser] = useState(() => {
    const stored = localStorage.getItem("foodUser");
    return stored ? JSON.parse(stored) : null;
  });
  const navigate = useNavigate();

  const loginUser = (userData) => {
    localStorage.setItem("foodUser", JSON.stringify(userData));
    setUser(userData);
  };

  const logout = () => {
    localStorage.removeItem("foodUser");
    setUser(null);
    navigate("/login");
  };

  useEffect(() => {
    if (user && user.role === "RESTAURANT_OWNER" && !user.approved) {
      localStorage.removeItem("foodUser");
      setUser(null);
      alert(
        "Your owner registration is pending approval. Please wait for Super Admin approval.",
      );
    }
  }, [user]);

  return (
    <div>
      <nav className="nav">
        <div className="brand">FoodOrderApp</div>
        <div>
          <Link to="/">Home</Link>
          {user ? (
            <>
              <Link to="/dashboard">Dashboard</Link>
              <button className="button secondary" onClick={logout}>
                Logout
              </button>
            </>
          ) : (
            <>
              <Link to="/login">Login</Link>
              <Link to="/register">Register</Link>
            </>
          )}
        </div>
      </nav>

      <div className="container">
        <Routes>
          <Route path="/" element={<HomePage user={user} />} />
          <Route
            path="/login"
            element={<LoginPage onLogin={loginUser} user={user} />}
          />
          <Route
            path="/superadmin"
            element={
              user && user.role === "SUPER_ADMIN" ? (
                <AdminDashboard />
              ) : (
                <Navigate to="/login" />
              )
            }
          />
          <Route path="/register" element={<RegisterPage />} />
          <Route
            path="/dashboard"
            element={
              user ? (
                <DashboardPage user={user} logout={logout} />
              ) : (
                <Navigate to="/login" />
              )
            }
          />
          <Route
            path="/cart"
            element={user ? <CartPage user={user} /> : <Navigate to="/login" />}
          />
          <Route
            path="/orders"
            element={
              user ? <OrderHistoryPage user={user} /> : <Navigate to="/login" />
            }
          />
          <Route path="*" element={<NotFound />} />
        </Routes>
      </div>
    </div>
  );
}

function HomePage({ user }) {
  const [query, setQuery] = useState("");
  const [products, setProducts] = useState([]);
  const [message, setMessage] = useState(
    "Search restaurants to filter available food items.",
  );

  const loadProducts = async (restaurantName = "") => {
    try {
      const response = await api.get("/products/search", {
        params: { restaurantName },
      });
      setProducts(response.data);
      setMessage(
        response.data.length
          ? "Showing matching food items."
          : "No items found for this restaurant name.",
      );
    } catch (error) {
      setProducts([]);
      setMessage("Unable to load products.");
    }
  };

  useEffect(() => {
    loadProducts("");
  }, []);

  return (
    <div>
      <div className="card">
        <div className="header">
          <div>
            <h2>Find food by restaurant</h2>
            <p>Search for a restaurant name and discover its menu.</p>
          </div>
        </div>
        <input
          className="input"
          placeholder="Enter restaurant name"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
        />
        <button className="button" onClick={() => loadProducts(query)}>
          Search
        </button>
      </div>

      <div className="message">{message}</div>
      <div className="grid grid-3">
        {products.map((product) => (
          <div className="card" key={product.id}>
            <h3>{product.name}</h3>
            <p>{product.description}</p>
            <p>
              <strong>Restaurant:</strong> {product.restaurantName}
            </p>
            <p>
              <strong>Price:</strong> ₹{product.price}
            </p>
            <p>
              <strong>Inventory:</strong> {product.inventory}
            </p>
            {user && user.role === "USER" ? (
              <AddToCartButton user={user} product={product} />
            ) : null}
          </div>
        ))}
      </div>
    </div>
  );
}

function AddToCartButton({ user, product }) {
  const [adding, setAdding] = useState(false);

  const addToCart = async () => {
    try {
      setAdding(true);
      await api.post("/cart/add", {
        username: user.username,
        productId: product.id,
        quantity: 1,
      });
      alert("Added to cart");
    } catch (err) {
      alert(err?.response?.data?.message || "Unable to add to cart");
    } finally {
      setAdding(false);
    }
  };

  return (
    <button
      className="button"
      disabled={adding || product.inventory <= 0}
      onClick={addToCart}
    >
      {product.inventory > 0 ? "Add to cart" : "Out of stock"}
    </button>
  );
}

function LoginPage({ onLogin, user }) {
  const navigate = useNavigate();
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");

  useEffect(() => {
    if (user) {
      if (user.role === "SUPER_ADMIN") navigate("/superadmin");
      else navigate("/dashboard");
    }
  }, [user, navigate]);

  const submit = async (event) => {
    event.preventDefault();
    try {
      const response = await api.post("/auth/login", { username, password });
      onLogin(response.data);
      if (response.data.role === "SUPER_ADMIN") navigate("/superadmin");
      else navigate("/dashboard");
    } catch (err) {
      setError(err?.response?.data?.message || "Login failed");
    }
  };

  return (
    <div className="card" style={{ maxWidth: 520, margin: "0 auto" }}>
      <h2>Login</h2>
      {error ? <div className="message">{error}</div> : null}
      <form onSubmit={submit}>
        <label>Username</label>
        <input
          className="input"
          value={username}
          onChange={(e) => setUsername(e.target.value)}
        />
        <label>Password</label>
        <input
          className="input"
          type="password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
        />
        <button className="button" type="submit">
          Login
        </button>
      </form>
    </div>
  );
}

function RegisterPage() {
  const navigate = useNavigate();
  const [form, setForm] = useState({
    username: "",
    password: "",
    role: "USER",
    restaurantName: "",
  });
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  const submit = async (event) => {
    event.preventDefault();
    try {
      await api.post("/auth/register", form);
      setMessage(
        "Registration submitted. If you registered as owner, wait for approval.",
      );
      setError("");
      setTimeout(() => navigate("/login"), 1200);
    } catch (err) {
      setError(err?.response?.data?.message || "Registration failed");
    }
  };

  return (
    <div className="card" style={{ maxWidth: 520, margin: "0 auto" }}>
      <h2>Register</h2>
      {message ? <div className="message">{message}</div> : null}
      {error ? <div className="message">{error}</div> : null}
      <form onSubmit={submit}>
        <label>Username</label>
        <input
          className="input"
          value={form.username}
          onChange={(e) => setForm({ ...form, username: e.target.value })}
        />
        <label>Password</label>
        <input
          className="input"
          type="password"
          value={form.password}
          onChange={(e) => setForm({ ...form, password: e.target.value })}
        />
        <label>Role</label>
        <select
          className="select"
          value={form.role}
          onChange={(e) => setForm({ ...form, role: e.target.value })}
        >
          <option value="USER">Normal User</option>
          <option value="RESTAURANT_OWNER">Restaurant Owner</option>
        </select>
        {form.role === "RESTAURANT_OWNER" ? (
          <>
            <label>Restaurant Name</label>
            <input
              className="input"
              value={form.restaurantName}
              onChange={(e) =>
                setForm({ ...form, restaurantName: e.target.value })
              }
            />
          </>
        ) : null}
        <button className="button" type="submit">
          Register
        </button>
      </form>
    </div>
  );
}

function DashboardPage({ user }) {
  if (user.role === "SUPER_ADMIN") return <AdminDashboard />;
  if (user.role === "RESTAURANT_OWNER") return <OwnerDashboard user={user} />;
  return <UserDashboard user={user} />;
}

function AdminDashboard() {
  const [pendingOwners, setPendingOwners] = useState([]);
  const [message, setMessage] = useState("");

  const loadPending = async () => {
    const response = await api.get("/auth/pending-owners");
    setPendingOwners(response.data);
  };

  useEffect(() => {
    loadPending();
  }, []);

  const approve = async (id, approved) => {
    try {
      await api.post(`/auth/owners/${id}/approve`, null, {
        params: { approved },
      });
      setMessage("Owner approval updated.");
      loadPending();
    } catch (err) {
      setMessage(err?.response?.data?.message || "Unable to update approval.");
    }
  };

  return (
    <div>
      <div className="card">
        <h2>Super Admin Dashboard</h2>
        <p>Approve or reject restaurant owner registrations.</p>
      </div>
      {message ? <div className="message">{message}</div> : null}
      <div className="grid grid-3">
        {pendingOwners.map((owner) => (
          <div className="card" key={owner.id}>
            <h3>{owner.username}</h3>
            <p>{owner.restaurantName}</p>
            <button className="button" onClick={() => approve(owner.id, true)}>
              Approve
            </button>
            <button
              className="button danger"
              style={{ marginLeft: 8 }}
              onClick={() => approve(owner.id, false)}
            >
              Reject
            </button>
          </div>
        ))}
        {pendingOwners.length === 0 && <p>No pending owner approvals.</p>}
      </div>
    </div>
  );
}

function OwnerDashboard({ user }) {
  const [orders, setOrders] = useState([]);
  const [ownerProducts, setOwnerProducts] = useState([]);
  const [productForm, setProductForm] = useState({
    name: "",
    description: "",
    price: "",
    inventory: "",
  });
  const [message, setMessage] = useState("");

  const loadOrders = async () => {
    const response = await api.get(`/orders/owner/${user.username}/pending`);
    setOrders(response.data);
  };

  const loadOwnerProducts = async () => {
    try {
      const response = await api.get(`/products/owner/${user.username}`);
      setOwnerProducts(response.data);
    } catch (err) {
      setOwnerProducts([]);
    }
  };

  useEffect(() => {
    loadOrders();
    loadOwnerProducts();
  }, [user.username]);

  const respond = async (orderId, approved) => {
    try {
      await api.post(`/orders/${orderId}/respond`, {
        username: user.username,
        approved,
      });
      setMessage("Order updated.");
      loadOrders();
    } catch (err) {
      setMessage(err?.response?.data?.message || "Unable to respond to order.");
    }
  };

  const addProduct = async (event) => {
    event.preventDefault();
    try {
      await api.post("/products/add", {
        ...productForm,
        price: parseFloat(productForm.price),
        inventory: parseInt(productForm.inventory, 10),
        username: user.username,
      });
      setMessage("Product added successfully.");
      setProductForm({ name: "", description: "", price: "", inventory: "" });
      loadOwnerProducts();
    } catch (err) {
      setMessage(err?.response?.data?.message || "Unable to add product.");
    }
  };

  return (
    <div>
      <div className="card">
        <h2>Owner Dashboard</h2>
        <p>
          Manage incoming orders and add new menu items for{" "}
          {user.restaurantName}.
        </p>
      </div>
      {message ? <div className="message">{message}</div> : null}
      <div className="card">
        <h3>Add New Product</h3>
        <form onSubmit={addProduct}>
          <label>Name</label>
          <input
            className="input"
            value={productForm.name}
            onChange={(e) =>
              setProductForm({ ...productForm, name: e.target.value })
            }
          />
          <label>Description</label>
          <input
            className="input"
            value={productForm.description}
            onChange={(e) =>
              setProductForm({ ...productForm, description: e.target.value })
            }
          />
          <label>Price</label>
          <input
            className="input"
            type="number"
            step="0.01"
            value={productForm.price}
            onChange={(e) =>
              setProductForm({ ...productForm, price: e.target.value })
            }
          />
          <label>Inventory</label>
          <input
            className="input"
            type="number"
            value={productForm.inventory}
            onChange={(e) =>
              setProductForm({ ...productForm, inventory: e.target.value })
            }
          />
          <button className="button" type="submit">
            Add Product
          </button>
        </form>
      </div>
      <div className="card">
        <h3>Your Restaurant Products</h3>
        {ownerProducts.length === 0 ? (
          <p>No products added yet.</p>
        ) : (
          <div className="grid grid-3">
            {ownerProducts.map((product) => (
              <div className="card" key={product.id}>
                <h4>{product.name}</h4>
                <p>{product.description}</p>
                <p>Price: ₹{product.price}</p>
                <p>Inventory: {product.inventory}</p>
              </div>
            ))}
          </div>
        )}
      </div>
      <div className="card">
        <h3>Pending Orders</h3>
        {orders.length === 0 ? (
          <p>No pending orders.</p>
        ) : (
          <div className="grid grid-3">
            {orders.map((order) => (
              <div className="card" key={order.id}>
                <h4>Order #{order.id}</h4>
                <p>Restaurant: {order.restaurantName}</p>
                <p>Total: ₹{order.totalAmount}</p>
                <p>
                  Status: <span className="status pending">{order.status}</span>
                </p>
                {(order.items || []).map((item) => (
                  <p key={item.productName}>
                    {item.productName} x{item.quantity}
                  </p>
                ))}
                <button
                  className="button"
                  onClick={() => respond(order.id, true)}
                >
                  Approve
                </button>
                <button
                  className="button danger"
                  onClick={() => respond(order.id, false)}
                >
                  Reject
                </button>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}

function UserDashboard({ user }) {
  const [products, setProducts] = useState([]);
  const [cartCount, setCartCount] = useState(0);

  const loadProducts = async () => {
    const response = await api.get("/products");
    setProducts(response.data);
  };

  const loadCart = async () => {
    try {
      const response = await api.get(`/cart/${user.username}`);
      setCartCount(response.data.length);
    } catch (err) {
      setCartCount(0);
    }
  };

  useEffect(() => {
    loadProducts();
    loadCart();
  }, [user.username]);

  return (
    <div>
      <div className="card">
        <h2>User Dashboard</h2>
        <p>
          Browse restaurants, add items to cart, place orders, and reorder from
          history.
        </p>
      </div>
      <div className="card header">
        <div>
          <h3>Welcome, {user.username}</h3>
          <p>Cart items: {cartCount}</p>
        </div>
        <div>
          <Link className="button" to="/cart">
            View Cart
          </Link>
          <Link className="button secondary" to="/orders">
            Order History
          </Link>
        </div>
      </div>
      <div className="grid grid-3">
        {products.map((product) => (
          <div className="card" key={product.id}>
            <h3>{product.name}</h3>
            <p>{product.description}</p>
            <p>
              <strong>Restaurant:</strong> {product.restaurantName}
            </p>
            <p>
              <strong>Price:</strong> ₹{product.price}
            </p>
            <p>
              <strong>Inventory:</strong> {product.inventory}
            </p>
            <AddToCartButton user={user} product={product} />
          </div>
        ))}
      </div>
    </div>
  );
}

function CartPage({ user }) {
  const [items, setItems] = useState([]);
  const [message, setMessage] = useState("");
  const [pendingOrder, setPendingOrder] = useState(null);
  const [now, setNow] = useState(Date.now());
  const navigate = useNavigate();

  const loadCart = async () => {
    try {
      const response = await api.get(`/cart/${user.username}`);
      setItems(response.data);
    } catch (err) {
      setItems([]);
    }
  };

  useEffect(() => {
    loadCart();
  }, [user.username]);

  useEffect(() => {
    if (!pendingOrder || pendingOrder.status !== "PENDING_PAYMENT") return;
    const timer = setInterval(() => setNow(Date.now()), 1000);
    return () => clearInterval(timer);
  }, [pendingOrder]);

  useEffect(() => {
    if (!pendingOrder || pendingOrder.status !== "PENDING_PAYMENT") return;
    const expiration = pendingOrder.paymentExpiresAt
      ? new Date(pendingOrder.paymentExpiresAt).getTime()
      : 0;
    if (Date.now() >= expiration) {
      setPendingOrder((prev) =>
        prev ? { ...prev, status: "PAYMENT_FAILED" } : prev,
      );
      setMessage("Payment window expired. Order failed.");
    }
  }, [now, pendingOrder]);

  const removeItem = async (cartItemId) => {
    try {
      await api.delete(`/cart/${user.username}/item/${cartItemId}`);
      loadCart();
    } catch (err) {
      setMessage("Unable to remove item.");
    }
  };

  const placeOrder = async () => {
    try {
      const response = await api.post("/orders/place", {
        username: user.username,
      });
      setPendingOrder(response.data);
      setMessage("Order placed. Please complete payment within 1 minute.");
      loadCart();
    } catch (err) {
      if (err?.response?.status === 404) {
        setMessage(
          "Order API not found. Please check backend route /api/orders/place.",
        );
      } else if (err?.response?.status >= 500) {
        setMessage("Server error while placing order. Please try again later.");
      } else {
        setMessage(err?.response?.data?.message || "Unable to place order.");
      }
    }
  };

  const getRemainingSeconds = () => {
    if (!pendingOrder?.paymentExpiresAt) return 0;
    const expiration = new Date(pendingOrder.paymentExpiresAt).getTime();
    return Math.max(0, Math.floor((expiration - now) / 1000));
  };

  const formatTimer = (seconds) => {
    const minutes = Math.floor(seconds / 60);
    const secs = seconds % 60;
    return `${minutes}:${secs.toString().padStart(2, "0")}`;
  };

  const isPaymentExpired = () => {
    return (
      pendingOrder &&
      pendingOrder.status === "PENDING_PAYMENT" &&
      getRemainingSeconds() <= 0
    );
  };

  const payOrder = async () => {
    if (!pendingOrder) return;
    try {
      const response = await api.post(`/orders/${pendingOrder.id}/pay`, {
        username: user.username,
      });
      setPendingOrder(response.data);
      setMessage("Payment completed. Waiting for restaurant approval.");
      navigate("");
    } catch (err) {
      if (err?.response?.status === 404) {
        setMessage(
          "Payment API not found. Please check backend route /api/orders/{orderId}/pay.",
        );
      } else if (err?.response?.status >= 500) {
        setMessage(
          "Server error while completing payment. Please try again later.",
        );
      } else {
        setMessage(err?.response?.data?.message || "Unable to complete payment.");
      }
    }
  };

  const renderPendingOrder = () => {
    if (!pendingOrder) return null;
    const remainingSeconds = getRemainingSeconds();

    return (
      <div className="card">
        <h3>Complete Payment</h3>
        <p>Order #{pendingOrder.id}</p>
        <p>Total: ₹{pendingOrder.totalAmount}</p>
        <p>
          Expires in: {formatTimer(remainingSeconds)}
        </p>
        {isPaymentExpired() ? (
          <p className="status failed">Payment period expired.</p>
        ) : (
          <button className="button" onClick={payOrder}>
            Pay Now
          </button>
        )}
      </div>
    );
  };

  return (
    <div>
      <div className="card">
        <h2>Your Cart</h2>
        {message ? <div className="message">{message}</div> : null}
        {items.length === 0 ? (
          <p>Your cart is empty.</p>
        ) : (
          <div>
            {items.map((item) => (
              <div key={item.id} className="card">
                <h4>{item.product.name}</h4>
                <p>Qty: {item.quantity}</p>
                <p>Price: ₹{item.product.price}</p>
                <button
                  className="button danger"
                  onClick={() => removeItem(item.id)}
                >
                  Remove
                </button>
              </div>
            ))}
            <button className="button" onClick={placeOrder}>
              Place Order
            </button>
          </div>
        )}
      </div>
      {renderPendingOrder()}
    </div>
  );
}

function OrderHistoryPage({ user }) {
  const [orders, setOrders] = useState([]);
  const [message, setMessage] = useState("");
  const [now, setNow] = useState(Date.now());

  const loadOrders = async () => {
    try {
      const response = await api.get(`/orders/user/${user.username}`);
      setOrders(response.data);
    } catch (err) {
      setMessage("Unable to load orders.");
    }
  };

  useEffect(() => {
    loadOrders();
  }, [user.username]);

  useEffect(() => {
    const timer = setInterval(() => setNow(Date.now()), 1000);
    return () => clearInterval(timer);
  }, []);

  const payOrder = async (orderId) => {
    try {
      await api.post(`/orders/${orderId}/pay`, { username: user.username });
      setMessage("Payment completed. Waiting for restaurant approval.");
      loadOrders();
    } catch (err) {
      if (err?.response?.status === 404) {
        setMessage(
          "Payment API not found. Please check backend route /api/orders/{orderId}/pay.",
        );
      } else if (err?.response?.status >= 500) {
        setMessage(
          "Server error while completing payment. Please try again later.",
        );
      } else {
        setMessage(
          err?.response?.data?.message || "Unable to complete payment.",
        );
      }
    }
  };

  const isPaymentExpired = (order) => {
    return (
      order.status === "PENDING_PAYMENT" &&
      order.paymentExpiresAt &&
      new Date(order.paymentExpiresAt) < new Date(now)
    );
  };

  const renderPaymentTimer = (order) => {
    if (!order.paymentExpiresAt) return null;
    const expiration = new Date(order.paymentExpiresAt).getTime();
    const remainingSeconds = Math.max(0, Math.floor((expiration - now) / 1000));
    const minutes = Math.floor(remainingSeconds / 60);
    const seconds = remainingSeconds % 60;
    return (
      <p>
        Time left: {minutes}:{seconds.toString().padStart(2, "0")}
      </p>
    );
  };

  const reorder = async (orderId) => {
    try {
      await api.post(`/orders/${orderId}/reorder`, { username: user.username });
      setMessage("Order items added back to cart.");
    } catch (err) {
      setMessage(err?.response?.data?.message || "Unable to reorder.");
    }
  };

  return (
    <div>
      <div className="card">
        <h2>Order History</h2>
        {message ? <div className="message">{message}</div> : null}
      </div>
      <div className="grid grid-3">
        {orders.length === 0 ? (
          <p>No orders done yet.</p>
        ) : (
          orders.map((order) => (
            <div className="card" key={order.id}>
              <h4>Order #{order.id}</h4>
              <p>Restaurant: {order.restaurantName}</p>
              <p>Total: ₹{order.totalAmount}</p>
              <p>
                Status:{" "}
                <span
                  className={`status ${order.status?.toLowerCase?.().includes("completed") ? "completed" : order.status?.toLowerCase?.().includes("failed") ? "failed" : "pending"}`}
                >
                  {order.status}
                </span>
              </p>
              {order.status === "PENDING_PAYMENT" ? (
                <div>
                  {renderPaymentTimer(order) || (
                    <p className="status pending">
                      Payment timer unavailable. Click Payment to complete.
                    </p>
                  )}
                  {isPaymentExpired(order) ? (
                    <p className="status failed">Payment period expired.</p>
                  ) : (
                    <button
                      className="button"
                      onClick={() => payOrder(order.id)}
                    >
                      Payment
                    </button>
                  )}
                </div>
              ) : null}
              <button
                className="button secondary"
                onClick={() => reorder(order.id)}
              >
                Reorder
              </button>
            </div>
          ))
        )}
      </div>
    </div>
  );
}

function NotFound() {
  return (
    <div className="card">
      <h2>Page not found</h2>
      <p>Please use the navigation menu to continue.</p>
    </div>
  );
}

export default App;
