import pandas as pd
import numpy as np
import random
import matplotlib.pyplot as plt
import seaborn as sns
import os

def generate_dataset(num_rows=1000, filename="backend/src/main/resources/ml/training-data.csv"):
    data = []

    for _ in range(num_rows):
        # Transaction details
        amount = round(random.uniform(10, 30000), 2)
        trust_score = round(random.uniform(0.1, 1.0), 2)
        previous_fraud_count = random.randint(0, 10)
        account_age_days = random.randint(10, 5000)
        num_recent_tx = random.randint(1, 30)
        avg_tx_amount = round(random.uniform(100, 20000), 2)
        country_match = random.choice([0, 1])
        device_trust_score = round(random.uniform(0.1, 1.0), 2)
        time_of_day = random.choice([0, 1])  # 0 = day, 1 = night

        # --- Fraud Logic (keep similar to training model’s behavior) ---
        # Risk increases with high amount, low trust, more previous frauds, and device mismatch
        risk = (
            (amount / 30000)
            + (1 - trust_score)
            + (previous_fraud_count / 10)
            + (1 - device_trust_score)
            + (1 - country_match)
        )

        # Fraud threshold — tweakable for dataset balance
        flagged = 1 if risk > 2.2 else 0

        data.append([
            amount, trust_score, previous_fraud_count, account_age_days,
            num_recent_tx, avg_tx_amount, country_match,
            device_trust_score, time_of_day, flagged
        ])

    # --- Create DataFrame ---
    columns = [
        "amount", "trust_score", "previous_fraud_count", "account_age_days",
        "num_recent_tx", "avg_tx_amount", "country_match",
        "device_trust_score", "time_of_day", "flagged"
    ]

    df = pd.DataFrame(data, columns=columns)

    # --- Ensure directory exists ---
    os.makedirs(os.path.dirname(filename), exist_ok=True)
    df.to_csv(filename, index=False)
    print(f"✅ Dataset generated and saved to: {filename}")
    print(f"📊 Fraudulent samples: {df['flagged'].sum()} / {len(df)} ({df['flagged'].mean() * 100:.2f}%)")

    # --- Visualization (optional) ---
    plt.figure(figsize=(5, 3))
    sns.countplot(x='flagged', data=df)
    plt.title('Fraudulent vs Legit Transactions')
    plt.xlabel('Flagged (1=Fraud, 0=Legit)')
    plt.ylabel('Count')
    plt.tight_layout()
    plt.show()

    return df


if __name__ == "__main__":
    df = generate_dataset(1000)
