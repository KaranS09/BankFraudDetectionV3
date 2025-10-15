const form = document.getElementById("transactionForm");
const alertBox = document.getElementById("alert");
const tableBody = document.getElementById("tableBody");
const ctx = document.getElementById("fraudChart").getContext("2d");

let fraudChart;

// --- Alert ---
const showAlert = (msg, isFraud = false) => {
  alertBox.innerText = msg;
  alertBox.className = "alert " + (isFraud ? "fraud" : "legit");
  alertBox.style.display = "block";
  setTimeout(() => (alertBox.style.display = "none"), 4000);
};

// --- Fetch & Render Table ---
const fetchTransactions = async () => {
  try {
    const res = await fetch("/api/transactions");
    const data = await res.json();
    renderTable(data);
    updateChart(data);
  } catch (err) {
    console.error(err);
  }
};

const renderTable = (transactions) => {
  tableBody.innerHTML = "";
  transactions.forEach((tx) => {
    const tr = document.createElement("tr");
    tr.innerHTML = `
      <td>${tx.amount}</td>
      <td>${tx.trustScore ?? tx.trust_score}</td>
      <td>${tx.previousFraudCount ?? tx.previous_fraud_count}</td>
      <td>${tx.accountAgeDays ?? tx.account_age_days}</td>
      <td>${tx.numRecentTx ?? tx.num_recent_tx}</td>
      <td>${tx.avgTxAmount ?? tx.avg_tx_amount}</td>
      <td>${tx.countryMatch === 1 ? "Match" : "Mismatch"}</td>
      <td>${tx.deviceTrustScore ?? tx.device_trust_score}</td>
      <td>${tx.timeOfDay === 1 ? "Night" : "Day"}</td>
      <td><span class="badge ${tx.flagged ? "fraud" : "legit"}">
          ${tx.flagged ? "Fraud" : "Legit"}
          </span></td>`;
    tableBody.appendChild(tr);
  });
};

// --- Chart.js Visualization ---
const updateChart = (transactions) => {
  const fraudCount = transactions.filter(tx => tx.flagged).length;
  const legitCount = transactions.length - fraudCount;

  const fraudTrust = transactions.filter(tx => tx.flagged).map(tx => tx.trustScore ?? tx.trust_score);
  const legitTrust = transactions.filter(tx => !tx.flagged).map(tx => tx.trustScore ?? tx.trust_score);

  const avgFraudTrust = fraudTrust.length ? (fraudTrust.reduce((a,b)=>a+b,0)/fraudTrust.length).toFixed(2) : 0;
  const avgLegitTrust = legitTrust.length ? (legitTrust.reduce((a,b)=>a+b,0)/legitTrust.length).toFixed(2) : 0;

  const chartData = {
    labels: ["Legit", "Fraud"],
    datasets: [
      {
        label: "Transaction Count",
        data: [legitCount, fraudCount],
        backgroundColor: ["#4caf50", "#ff4d4d"],
        borderWidth: 1
      }
    ]
  };

  const options = {
    responsive: true,
    plugins: {
      legend: { position: "bottom" },
      title: {
        display: true,
        text: `Average Trust Score — Legit: ${avgLegitTrust} | Fraud: ${avgFraudTrust}`,
        color: "#fff"
      }
    },
    scales: {
      y: {
        ticks: { color: "#fff" },
        grid: { color: "rgba(255,255,255,0.2)" },
        beginAtZero: true
      },
      x: {
        ticks: { color: "#fff" },
        grid: { color: "rgba(255,255,255,0.2)" }
      }
    }
  };

  if (fraudChart) {
    fraudChart.data = chartData;
    fraudChart.options = options;
    fraudChart.update();
  } else {
    fraudChart = new Chart(ctx, {
      type: "bar",
      data: chartData,
      options: options
    });
  }
};

// --- Form Submit Handler ---
form.addEventListener("submit", async (e) => {
  e.preventDefault();
  const formData = Object.fromEntries(new FormData(form).entries());

  const payload = {
    amount: parseFloat(formData.amount),
    trustScore: parseFloat(formData.trust_score),
    previousFraudCount: parseInt(formData.previous_fraud_count),
    accountAgeDays: parseInt(formData.account_age_days),
    numRecentTx: parseInt(formData.num_recent_tx),
    avgTxAmount: parseFloat(formData.avg_tx_amount),
    countryMatch: parseInt(formData.country_match),
    deviceTrustScore: parseFloat(formData.device_trust_score),
    timeOfDay: parseInt(formData.time_of_day)
  };

  try {
    const res = await fetch("/api/transactions", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload),
    });
    const data = await res.json();
    if (data.flagged !== undefined) {
      showAlert(
        data.flagged ? "⚠️ Transaction Flagged as FRAUD!" : "✅ Transaction is Legitimate",
        data.flagged
      );
      fetchTransactions();
    } else {
      showAlert("❌ Failed to submit transaction");
    }
  } catch (err) {
    console.error(err);
    showAlert("❌ Error submitting transaction");
  }
  form.reset();
});

fetchTransactions();
