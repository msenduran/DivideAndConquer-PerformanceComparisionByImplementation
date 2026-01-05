import pandas as pd
import numpy as np
import matplotlib.pyplot as plt

# Median times (ms) taken from your output
rows = [
    {"Label": "10k", "N": 10_000,
     "std::sort": 1.78928,
     "Seq MergeSort": 1.03038,
     "Parallel MergeSort (thread)": 1.08421,
     "Parallel MergeSort (async)": 1.10466},

    {"Label": "100k", "N": 100_000,
     "std::sort": 22.1822,
     "Seq MergeSort": 13.4824,
     "Parallel MergeSort (thread)": 13.5081,
     "Parallel MergeSort (async)": 13.7694},

    {"Label": "1M", "N": 1_000_000,
     "std::sort": 255.921,
     "Seq MergeSort": 147.089,
     "Parallel MergeSort (thread)": 35.7403,
     "Parallel MergeSort (async)": 44.4477},

    {"Label": "10M", "N": 10_000_000,
     "std::sort": 2785.14,
     "Seq MergeSort": 1663.49,
     "Parallel MergeSort (thread)": 285.289,
     "Parallel MergeSort (async)": 279.014},
]

df = pd.DataFrame(rows)

x = np.arange(len(df["Label"]))

# Plot 1: Linear scale, zoomed to 2000 ms max (std::sort @ 10M will be off-chart)
plt.figure(figsize=(12, 7))
for col in [c for c in df.columns if c not in ("Label", "N")]:
    plt.plot(x, df[col].values, marker='o', linewidth=2, label=col)

plt.xticks(x, df["Label"])
plt.xlabel("Array size (N)")
plt.ylabel("Median time (ms)")
plt.title("MergeSort benchmark (median runtimes) — linear scale (0–2000 ms)")
plt.ylim(0, 2000)
plt.grid(True, linestyle='--', linewidth=0.5)
plt.legend()
plt.tight_layout()
plt.show()

# Plot 2: Linear scale, higher limit to include std::sort at 10M
plt.figure(figsize=(12, 7))
for col in [c for c in df.columns if c not in ("Label", "N")]:
    plt.plot(x, df[col].values, marker='o', linewidth=2, label=col)

plt.xticks(x, df["Label"])
plt.xlabel("Array size (N)")
plt.ylabel("Median time (ms)")
plt.title("MergeSort benchmark (median runtimes) — linear scale (0–3000 ms)")
plt.ylim(0, 3000)
plt.grid(True, linestyle='--', linewidth=0.5)
plt.legend()
plt.tight_layout()
plt.show()
