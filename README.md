# Batagelj-Zaveršnik Algorithm for Social Networks (Java)

## Description
This project implements, tests, and applies the **Batagelj-Zaveršnik algorithm** for **k-core decomposition** and **shell index computation** in undirected social networks using the **JUNG library**.  

It provides a generic implementation applicable to any undirected network and includes tools for:
- Extracting any k-core as a separate network
- Computing centrality metrics (degree, betweenness, closeness, eigenvector)
- Macroscopic k-core network analysis
- Graphical analysis and Spearman correlation computations

---

## Features
- Batagelj-Zaveršnik k-core decomposition
- Straightforward reference algorithm for shell indices
- Synthetic network generators:
  - Erdos-Renyi random graphs
  - Barabasi-Albert preferential attachment
  - Core-periphery networks
- Empirical analysis on real social networks
- Spearman correlation of shell index with centrality metrics
- Computation of macroscopic k-core characteristics:
  - Number of nodes and edges
  - Density, connected components
  - Largest component fraction
  - Small-world coefficient
  - Diameter and clustering coefficient

---

## File Structure

```
social-network-kcore/
├─ src/
│  ├─ Main.java
│  ├─ BatageljZaversnik.java
│  ├─ Metrike.java
│  ├─ MacroscopicCharacteristics.java
│  ├─ ErdosRenyiGen.java
│  ├─ BarabasiAlbertModel.java
│  ├─ CorePeripheryModel.java
│  ├─ ComponentsClustererBFS.java
│  └─ ComponentClustererU.java
├─ graphs/                  # primeri mreža (csv/txt)
├─ metrike/                 # output metrika
├─ tempCentralities/        # privremeni rezultati
├─ lib/                     # JAR-ovi: jung.jar, commons-math3.jar, commons-csv.jar
├─ .gitignore
└─ README.md
```

---

## Requirements
- Java 11+
- [JUNG library](https://github.com/jrtom/jung)
- Apache Commons Math (for Spearman correlation)
- Apache Commons CSV (for CSV I/O)

---

## How to Compile and Run
1. Clone the repository:

```
bash git clone https://github.com/nadjabozic/social-network-kcore.git
```

2. Navigate to the source folder:

```
cd social-network-kcore/src
```

3. Compile all classes (include JUNG, Commons Math, and CSV JARs):

```
javac -cp ".;path/to/jung.jar;path/to/commons-math3.jar;path/to/commons-csv.jar" *.java
```

4. Run the main program:

```
java -cp ".;path/to/jung.jar;path/to/commons-math3.jar;path/to/commons-csv.jar" Main
```

5. Follow console prompts to:

- Load small or synthetic networks
- Compute k-cores
- Compute shell indices
- Export centralities and macroscopic characteristics

## Testing

- Small hand-crafted graphs (15-20 nodes)
- Synthetic large networks:
    - Erdos-Renyi
    - Barabasi-Albert
    - Core-periphery
- Reference shell index computation for verification
- Real social network datasets (e.g., Facebook, CA-HepPh)

## Analysis

- Compute shell indices vs degree and centrality metrics
- Graphical plotting: x-axis = shell index, y-axis = degree/centrality
- Compute Spearman correlation coefficients
- Track macroscopic properties of k-cores as k increases