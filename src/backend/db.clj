(ns backend.db
  "Database schema creation, connection management, and idempotent seed data."
  (:require [next.jdbc :as jdbc]))

(def db-file "loom.db")

(defn datasource
  "Create a SQLite datasource pointing to the embedded db file."
  []
  (jdbc/get-datasource {:dbtype "sqlite" :dbname db-file}))

(defn create-tables!
  "Idempotently create all application tables."
  [ds]
  (jdbc/execute! ds ["
    CREATE TABLE IF NOT EXISTS products (
      id          TEXT PRIMARY KEY,
      name        TEXT NOT NULL,
      sku         TEXT NOT NULL UNIQUE,
      description TEXT NOT NULL DEFAULT '',
      category    TEXT NOT NULL DEFAULT 'General',
      created_at  TEXT NOT NULL DEFAULT (datetime('now')),
      updated_at  TEXT NOT NULL DEFAULT (datetime('now'))
    )"])
  (jdbc/execute! ds ["
    CREATE TABLE IF NOT EXISTS inventory_items (
      id                  TEXT PRIMARY KEY,
      product_id          TEXT NOT NULL UNIQUE REFERENCES products(id),
      warehouse_location  TEXT NOT NULL DEFAULT '',
      quantity_on_hand    INTEGER NOT NULL DEFAULT 0,
      reorder_threshold   INTEGER NOT NULL DEFAULT 10,
      updated_at          TEXT NOT NULL DEFAULT (datetime('now'))
    )"])
  (jdbc/execute! ds ["
    CREATE TABLE IF NOT EXISTS inventory_adjustments (
      id               TEXT PRIMARY KEY,
      adjustment_date  TEXT NOT NULL DEFAULT (datetime('now')),
      reason           TEXT NOT NULL,
      note             TEXT NOT NULL DEFAULT '',
      created_at       TEXT NOT NULL DEFAULT (datetime('now'))
    )"])
  (jdbc/execute! ds ["
    CREATE TABLE IF NOT EXISTS adjustment_line_items (
      id              TEXT PRIMARY KEY,
      adjustment_id   TEXT NOT NULL REFERENCES inventory_adjustments(id),
      product_id      TEXT NOT NULL REFERENCES products(id),
      quantity_change INTEGER NOT NULL,
      note            TEXT NOT NULL DEFAULT ''
    )"])
  :ok)

(defn empty-table?
  "Returns true if the given table has zero rows."
  [ds table]
  (let [sql (str "SELECT COUNT(*) AS cnt FROM " (name table))]
    (zero? (:cnt (first (jdbc/execute! ds [sql]))))))

;; ── Seed data ────────────────────────────────────────────

(def seed-products
  [{:id "p-001" :name "Ergonomic Desk Chair"        :sku "CHR-1001" :description "Mesh back, adjustable lumbar support and armrests. Rated for 300 lbs."                    :category "Furniture"}
   {:id "p-002" :name "Standing Desk Frame"          :sku "DSK-2001" :description "Electric height-adjustable frame, dual motor. Fits tops up to 72″."                        :category "Furniture"}
   {:id "p-003" :name "27\" 4K Monitor"              :sku "MON-3001" :description "IPS panel, 3840×2160, USB-C with 65 W power delivery, VESA mountable."                    :category "Electronics"}
   {:id "p-004" :name "Mechanical Keyboard"          :sku "KYB-4001" :description "Hot-swappable switches, PBT keycaps, per-key RGB, USB-C detachable cable."                :category "Electronics"}
   {:id "p-005" :name "Wireless Mouse"               :sku "MSE-5001" :description "Ergonomic vertical design, dual-mode Bluetooth + 2.4 GHz, 4000 DPI sensor."               :category "Electronics"}
   {:id "p-006" :name "USB-C Hub 7-in-1"             :sku "HUB-6001" :description "HDMI 4K@60 Hz, 3× USB-A 3.0, SD/microSD, 100 W PD pass-through."                          :category "Electronics"}
   {:id "p-007" :name "Noise-Cancelling Headphones"  :sku "AUD-7001" :description "Over-ear, ANC, 30 hr battery, multipoint Bluetooth 5.3, fold-flat design."                :category "Electronics"}
   {:id "p-008" :name "Heavy-Duty Shelving Unit"     :sku "SHL-8001" :description "5-tier steel wire shelving, 2000 lb total capacity, 48″×24″×72″, leveling feet."         :category "Storage"}
   {:id "p-009" :name "Storage Bin Set (6-pack)"     :sku "BIN-9001" :description "Stackable clear polypropylene bins with lids, 12 qt each, label-ready front."              :category "Storage"}
   {:id "p-010" :name "Packing Tape Dispenser"       :sku "PKG-0001" :description "Heavy-duty metal tape gun, 2″ core, adjustable brake tension."                              :category "Office Supplies"}
   {:id "p-011" :name "Corrugated Box Bundle (25)"   :sku "BOX-1101" :description "Single-wall kraft boxes, 18″×14″×12″, 32 ECT, sold in bundles of 25."                      :category "Office Supplies"}
   {:id "p-012" :name "Label Printer"                :sku "PRN-1201" :description "Thermal transfer, 4″×6″ labels, USB + Ethernet, 203 DPI, compatible with major WMS."       :category "Electronics"}
   {:id "p-013" :name "Anti-Fatigue Floor Mat"       :sku "MAT-1301" :description "3/4″ thick foam, beveled edges, 24″×36″, black, for standing workstations."                :category "Furniture"}
   {:id "p-014" :name "Cable Management Tray"        :sku "CBL-1401" :description "Under-desk steel tray, 16″×6″, clamp-on, holds power strips up to 14″ wide."                :category "Office Supplies"}
   {:id "p-015" :name "Monitor Arm (Dual)"           :sku "ARM-1501" :description "Gas-spring dual arm, fits 17–32″ screens, clamp + grommet mount, integrated cable channels.":category "Furniture"}])

(def seed-inventory
  [{:id "inv-001" :product_id "p-001" :warehouse_location "A-12-03" :quantity_on_hand 42 :reorder_threshold 10}
   {:id "inv-002" :product_id "p-002" :warehouse_location "A-12-04" :quantity_on_hand 15 :reorder_threshold 5}
   {:id "inv-003" :product_id "p-003" :warehouse_location "B-04-01" :quantity_on_hand 68 :reorder_threshold 20}
   {:id "inv-004" :product_id "p-004" :warehouse_location "B-04-02" :quantity_on_hand 124 :reorder_threshold 30}
   {:id "inv-005" :product_id "p-005" :warehouse_location "B-04-03" :quantity_on_hand 89 :reorder_threshold 25}
   {:id "inv-006" :product_id "p-006" :warehouse_location "B-05-01" :quantity_on_hand 37 :reorder_threshold 15}
   {:id "inv-007" :product_id "p-007" :warehouse_location "B-05-02" :quantity_on_hand 3  :reorder_threshold 10}
   {:id "inv-008" :product_id "p-008" :warehouse_location "C-02-01" :quantity_on_hand 8  :reorder_threshold 5}
   {:id "inv-009" :product_id "p-009" :warehouse_location "C-02-02" :quantity_on_hand 56 :reorder_threshold 12}
   {:id "inv-010" :product_id "p-010" :warehouse_location "D-01-01" :quantity_on_hand 210 :reorder_threshold 40}
   {:id "inv-011" :product_id "p-011" :warehouse_location "D-01-02" :quantity_on_hand 72 :reorder_threshold 20}
   {:id "inv-012" :product_id "p-012" :warehouse_location "B-05-03" :quantity_on_hand 19 :reorder_threshold 8}
   {:id "inv-013" :product_id "p-013" :warehouse_location "A-12-05" :quantity_on_hand 2  :reorder_threshold 6}
   {:id "inv-014" :product_id "p-014" :warehouse_location "D-01-03" :quantity_on_hand 145 :reorder_threshold 30}
   {:id "inv-015" :product_id "p-015" :warehouse_location "A-12-06" :quantity_on_hand 27 :reorder_threshold 10}])

(def seed-adjustments
  [{:id "adj-001" :reason "Initial stock count"       :note ""                              :date "2025-01-10T09:00:00Z"
    :lines [{:id "ali-001" :product_id "p-001" :quantity_change 50 :note ""}
            {:id "ali-002" :product_id "p-002" :quantity_change 20 :note ""}
            {:id "ali-003" :product_id "p-003" :quantity_change 75 :note ""}
            {:id "ali-004" :product_id "p-004" :quantity_change 130 :note ""}
            {:id "ali-005" :product_id "p-005" :quantity_change 100 :note ""}
            {:id "ali-006" :product_id "p-006" :quantity_change 40 :note ""}
            {:id "ali-007" :product_id "p-007" :quantity_change 15 :note ""}
            {:id "ali-008" :product_id "p-008" :quantity_change 12 :note ""}
            {:id "ali-009" :product_id "p-009" :quantity_change 60 :note ""}
            {:id "ali-010" :product_id "p-010" :quantity_change 200 :note ""}
            {:id "ali-011" :product_id "p-011" :quantity_change 80 :note ""}
            {:id "ali-012" :product_id "p-012" :quantity_change 25 :note ""}
            {:id "ali-013" :product_id "p-013" :quantity_change 10 :note ""}
            {:id "ali-014" :product_id "p-014" :quantity_change 150 :note ""}
            {:id "ali-015" :product_id "p-015" :quantity_change 30 :note ""}]}
   {:id "adj-002" :reason "Customer shipment"         :note "Order #ORD-4281 – Lakeside Co." :date "2025-01-12T14:30:00Z"
    :lines [{:id "ali-016" :product_id "p-001" :quantity_change -3 :note ""}
            {:id "ali-017" :product_id "p-003" :quantity_change -4 :note ""}
            {:id "ali-018" :product_id "p-005" :quantity_change -5 :note ""}
            {:id "ali-019" :product_id "p-007" :quantity_change -2 :note ""}]}
   {:id "adj-003" :reason "Supplier restock"          :note "PO #5921 – OfficeSource Inc."   :date "2025-01-15T08:00:00Z"
    :lines [{:id "ali-020" :product_id "p-004" :quantity_change 20 :note ""}
            {:id "ali-021" :product_id "p-005" :quantity_change 15 :note ""}
            {:id "ali-022" :product_id "p-010" :quantity_change 30 :note ""}]}
   {:id "adj-004" :reason "Customer shipment"         :note "Order #ORD-4307 – Brightbox"    :date "2025-01-18T11:15:00Z"
    :lines [{:id "ali-023" :product_id "p-001" :quantity_change -5 :note ""}
            {:id "ali-024" :product_id "p-004" :quantity_change -8 :note ""}
            {:id "ali-025" :product_id "p-006" :quantity_change -3 :note ""}
            {:id "ali-026" :product_id "p-011" :quantity_change -2 :note ""}
            {:id "ali-027" :product_id "p-007" :quantity_change -2 :note ""}]}
   {:id "adj-005" :reason "Damaged in transit"        :note "Carrier report #CR-1192"        :date "2025-01-20T16:45:00Z"
    :lines [{:id "ali-028" :product_id "p-007" :quantity_change -3 :note "Box crushed, headphones damaged beyond repair"}
            {:id "ali-029" :product_id "p-013" :quantity_change -1 :note "Tear in middle of mat"}]}
   {:id "adj-006" :reason "Cycle count correction"    :note "Monthly audit – Warehouse B"    :date "2025-01-25T10:00:00Z"
    :lines [{:id "ali-030" :product_id "p-003" :quantity_change -3 :note "Found 3 fewer than system recorded"}
            {:id "ali-031" :product_id "p-009" :quantity_change -4 :note "Miscount from previous restock"}
            {:id "ali-032" :product_id "p-014" :quantity_change -5 :note "5 trays unaccounted for"}]}
   {:id "adj-007" :reason "Customer return"           :note "RMA #112 – undamaged"           :date "2025-01-28T13:20:00Z"
    :lines [{:id "ali-033" :product_id "p-005" :quantity_change 1 :note ""}
            {:id "ali-034" :product_id "p-012" :quantity_change 1 :note ""}]}
   {:id "adj-008" :reason "Supplier restock"          :note "PO #5988 – ErgoDepot"           :date "2025-02-01T07:30:00Z"
    :lines [{:id "ali-035" :product_id "p-002" :quantity_change 5 :note ""}
            {:id "ali-036" :product_id "p-008" :quantity_change 4 :note ""}
            {:id "ali-037" :product_id "p-015" :quantity_change 5 :note ""}]}
   {:id "adj-009" :reason "Customer shipment"         :note "Order #ORD-4450 – GreenLeaf"    :date "2025-02-05T09:00:00Z"
    :lines [{:id "ali-038" :product_id "p-003" :quantity_change -2 :note ""}
            {:id "ali-039" :product_id "p-006" :quantity_change -1 :note ""}
            {:id "ali-040" :product_id "p-011" :quantity_change -6 :note ""}
            {:id "ali-041" :product_id "p-015" :quantity_change -3 :note ""}]}
   {:id "adj-010" :reason "Warehouse re-org"           :note "Moved items to new bin layout" :date "2025-02-10T15:00:00Z"
    :lines [{:id "ali-042" :product_id "p-013" :quantity_change -1 :note "Relocated – found scuffed, marked as damaged"}
            {:id "ali-043" :product_id "p-002" :quantity_change -2 :note "Floor models moved to showroom (not saleable)"}]}])

(defn seed-products!
  [ds]
  (doseq [p seed-products]
    (jdbc/execute! ds
      ["INSERT OR IGNORE INTO products (id, name, sku, description, category) VALUES (?, ?, ?, ?, ?)"
       (:id p) (:name p) (:sku p) (:description p) (:category p)])))

(defn seed-inventory!
  [ds]
  (doseq [i seed-inventory]
    (jdbc/execute! ds
      ["INSERT OR IGNORE INTO inventory_items (id, product_id, warehouse_location, quantity_on_hand, reorder_threshold) VALUES (?, ?, ?, ?, ?)"
       (:id i) (:product_id i) (:warehouse_location i) (:quantity_on_hand i) (:reorder_threshold i)])))

(defn seed-adjustments!
  [ds]
  (doseq [adj seed-adjustments]
    (jdbc/execute! ds
      ["INSERT OR IGNORE INTO inventory_adjustments (id, adjustment_date, reason, note) VALUES (?, ?, ?, ?)"
       (:id adj) (:date adj) (:reason adj) (:note adj)])
    (doseq [line (:lines adj)]
      (jdbc/execute! ds
        ["INSERT OR IGNORE INTO adjustment_line_items (id, adjustment_id, product_id, quantity_change, note) VALUES (?, ?, ?, ?, ?)"
         (:id line) (:id adj) (:product_id line) (:quantity_change line) (:note line)]))))

(defn seed-data!
  "Idempotently seed all tables with demo data. Safe to call multiple times."
  [ds]
  (when (empty-table? ds :products)
    (println "Seeding demo data…")
    (seed-products! ds)
    (seed-inventory! ds)
    (seed-adjustments! ds)
    (println (str "Seeded " (count seed-products) " products, "
                  (count seed-inventory) " inventory records, "
                  (count seed-adjustments) " adjustments.")))
  :ok)

(defn init!
  "Full database initialization: create tables, then seed if empty."
  [ds]
  (create-tables! ds)
  (seed-data! ds))
