import pandas as pd
import numpy as np
import matplotlib.pyplot as plt

rows = [
    {"Label": "10k", "N": 10_000, "Arrays.sort": 1.377, "Arrays.parallelSort": 2.090, "Seq QuickSort": 1.090,
     "Naive 2-Threads/Call": 6975.174, "Capped Threads": 1.449, "ForkJoin (best threshold)": np.nan},
    {"Label": "100k", "N": 100_000, "Arrays.sort": 6.543, "Arrays.parallelSort": 2.045, "Seq QuickSort": 12.258,
     "Naive 2-Threads/Call": np.nan, "Capped Threads": 10.722, "ForkJoin (best threshold)": 5.905},
    {"Label": "1M", "N": 1_000_000, "Arrays.sort": 90.879, "Arrays.parallelSort": 17.924, "Seq QuickSort": 111.034,
     "Naive 2-Threads/Call": np.nan, "Capped Threads": 58.081, "ForkJoin (best threshold)": 22.197},
    {"Label": "10M", "N": 10_000_000, "Arrays.sort": 788.341, "Arrays.parallelSort": 156.832, "Seq QuickSort": 1006.175,
     "Naive 2-Threads/Call": np.nan, "Capped Threads": 368.627, "ForkJoin (best threshold)": 210.126},
]
df = pd.DataFrame(rows)

x = np.arange(len(df["Label"]))

# Plot 1: Linear scale, zoomed to 2000 ms max (so naive is off-chart, others readable)
plt.figure(figsize=(12, 7))
for col in [c for c in df.columns if c not in ("Label", "N")]:
    plt.plot(x, df[col].values, marker='o', linewidth=2, label=col)

plt.xticks(x, df["Label"])
plt.xlabel("Array size (N)")
plt.ylabel("Median time (ms)")
plt.title("Sorting benchmark (median runtimes) — linear scale (0–2000 ms)")
plt.ylim(0, 2000)
plt.grid(True, linestyle='--', linewidth=0.5)
plt.legend()
plt.tight_layout()
plt.show()

# Plot 2: Linear scale without naive, with y-limit high enough to show capped and others
plt.figure(figsize=(12, 7))
for col in [c for c in df.columns if c not in ("Label", "N", "Naive 2-Threads/Call")]:
    plt.plot(x, df[col].values, marker='o', linewidth=2, label=col)

plt.xticks(x, df["Label"])
plt.xlabel("Array size (N)")
plt.ylabel("Median time (ms)")
plt.title("Sorting benchmark (median runtimes) — linear scale (without naive)")
plt.ylim(0, 1100)  # shows Capped (up to ~369 ms) and Seq QS (~1006 ms)
plt.grid(True, linestyle='--', linewidth=0.5)
plt.legend()
plt.tight_layout()
plt.show()
