(ns backend.handler
  "Ring handlers for all API endpoints."
  (:require [cheshire.core :as json]
            [next.jdbc :as jdbc]
            [clojure.string :as str]))

;; ── Helpers ──────────────────────────────────────────────

(defn json-resp
  "Return a Ring response map with JSON body and given status."
  ([status body] (json-resp status body {}))
  ([status body extra-headers]
   {:status status
    :headers (merge {"Content-Type" "application/json; charset=utf-8"} extra-headers)
    :body (json/generate-string body)}))

(defn read-json-body
  "Parse the request body as JSON, returning nil on failure."
  [request]
  (try (json/parse-string (slurp (:body request)) true)
       (catch Exception _ nil)))

(defn uuid-str [] (str (java.util.UUID/randomUUID)))
(defn now-str [] (.format java.time.format.DateTimeFormatter/ISO_INSTANT (java.time.Instant/now)))

;; ── Inventory ─────────────────────────────────────────────

(defn get-inventory
  "GET /api/inventory — list all inventory items with product details.
   Optional query params: ?q=search&category=CAT&lowstock=true"
  [{{:keys [q category lowstock]} :params ds :db}]
  (let [base-sql (str "SELECT i.id, i.product_id, i.warehouse_location, i.quantity_on_hand, "
                       "i.reorder_threshold, i.updated_at, "
                       "p.name AS product_name, p.sku, p.description, p.category "
                       "FROM inventory_items i "
                       "JOIN products p ON i.product_id = p.id WHERE 1=1")
        params   (cond-> []
                   q        (conj (str "%" q "%") (str " AND (p.name LIKE ? OR p.sku LIKE ? OR p.category LIKE ?)"))
                   category (conj category " AND p.category = ?")
                   lowstock (conj " AND i.quantity_on_hand <= i.reorder_threshold"))
        sql      (reduce (fn [s part]
                          (if (string? part) (str s part) s))
                         base-sql
                         (take-nth 2 (rest params)))
        bindings (keep-indexed (fn [i v] (when (even? i) v)) params)
        rows     (jdbc/execute! ds (into [sql] bindings))]
    (json-resp 200 {:items rows})))

;; ── Products ──────────────────────────────────────────────

(defn get-products
  "GET /api/products — list all products, optional ?q= search."
  [{{:keys [q]} :params ds :db}]
  (let [sql  (if q
               "SELECT * FROM products WHERE name LIKE ? OR sku LIKE ? OR category LIKE ? ORDER BY name"
               "SELECT * FROM products ORDER BY name")
        rows (if q
               (jdbc/execute! ds [sql (str "%" q "%") (str "%" q "%") (str "%" q "%")])
               (jdbc/execute! ds [sql]))]
    (json-resp 200 {:items rows})))

(defn get-product
  "GET /api/products/:id — single product with inventory data."
  [{{:keys [id]} :path-params ds :db}]
  (let [product   (first (jdbc/execute! ds ["SELECT * FROM products WHERE id = ?" id]))
        inventory (first (jdbc/execute! ds ["SELECT * FROM inventory_items WHERE product_id = ?" id]))]
    (if product
      (json-resp 200 {:product (assoc product :inventory inventory)})
      (json-resp 404 {:error "Product not found"}))))

(defn create-product
  "POST /api/products — create a new product and its inventory record."
  [{body :body-params ds :db}]
  (let [pid     (uuid-str)
        now     (now-str)
        prod    {:id pid :name (:name body) :sku (:sku body)
                 :description (or (:description body) "")
                 :category (or (:category body) "General")
                 :created_at now :updated_at now}
        inv     {:id (uuid-str) :product_id pid
                 :warehouse_location (or (:warehouse_location body) "")
                 :quantity_on_hand (or (:quantity_on_hand body) 0)
                 :reorder_threshold (or (:reorder_threshold body) 10)
                 :updated_at now}]
    (try
      (jdbc/execute! ds
        ["INSERT INTO products (id, name, sku, description, category, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?)"
         (:id prod) (:name prod) (:sku prod) (:description prod) (:category prod) (:created_at prod) (:updated_at prod)])
      (jdbc/execute! ds
        ["INSERT INTO inventory_items (id, product_id, warehouse_location, quantity_on_hand, reorder_threshold, updated_at) VALUES (?, ?, ?, ?, ?, ?)"
         (:id inv) (:product_id inv) (:warehouse_location inv) (:quantity_on_hand inv) (:reorder_threshold inv) (:updated_at inv)])
      (json-resp 201 {:product (assoc prod :inventory inv)})
      (catch Exception e
        (let [msg (.getMessage e)]
          (if (str/includes? msg "UNIQUE")
            (json-resp 409 {:error "A product with that SKU already exists"})
            (do (println "Error creating product:" msg)
                (json-resp 500 {:error "Failed to create product"}))))))))

(defn update-product
  "PUT /api/products/:id — update an existing product."
  [{{:keys [id]} :path-params body :body-params ds :db}]
  (let [existing (first (jdbc/execute! ds ["SELECT * FROM products WHERE id = ?" id]))]
    (if-not existing
      (json-resp 404 {:error "Product not found"})
      (try
        (let [now (now-str)
              name (or (:name body) (:name existing))
              sku  (or (:sku body) (:sku existing))
              desc (or (:description body) (:description existing))
              cat  (or (:category body) (:category existing))
              wh   (:warehouse_location body)
              qoh  (:quantity_on_hand body)
              rt   (:reorder_threshold body)]
          (jdbc/execute! ds
            ["UPDATE products SET name = ?, sku = ?, description = ?, category = ?, updated_at = ? WHERE id = ?"
             name sku desc cat now id])
          (when (or wh qoh rt)
            (jdbc/execute! ds
              [(str "UPDATE inventory_items SET "
                    (str/join ", " (filter some? [(when wh "warehouse_location = ?")
                                                   (when qoh "quantity_on_hand = ?")
                                                   (when rt "reorder_threshold = ?")]))
                    ", updated_at = ? WHERE product_id = ?")
               (conj (into [] (filter some? [wh qoh rt])) now id)]))
          (let [product   (first (jdbc/execute! ds ["SELECT * FROM products WHERE id = ?" id]))
                inventory (first (jdbc/execute! ds ["SELECT * FROM inventory_items WHERE product_id = ?" id]))]
            (json-resp 200 {:product (assoc product :inventory inventory)})))
        (catch Exception e
          (let [msg (.getMessage e)]
            (if (str/includes? msg "UNIQUE")
              (json-resp 409 {:error "A product with that SKU already exists"})
              (do (println "Error updating product:" msg)
                  (json-resp 500 {:error "Failed to update product"})))))))))

(defn delete-product
  "DELETE /api/products/:id — soft-delete: clear SKU and mark description."
  [{{:keys [id]} :path-params ds :db}]
  (let [existing (first (jdbc/execute! ds ["SELECT * FROM products WHERE id = ?" id]))]
    (if-not existing
      (json-resp 404 {:error "Product not found"})
      (do
        (jdbc/execute! ds
          ["UPDATE products SET sku = ('DELETED-' || id), description = '[Deleted] ' || description, updated_at = ? WHERE id = ?"
           (now-str) id])
        (json-resp 200 {:deleted true})))))

;; ── Adjustments ───────────────────────────────────────────

(defn get-adjustments
  "GET /api/adjustments — list all adjustments with line-item counts.
   Optional ?product_id= filter."
  [{{:keys [product_id]} :params ds :db}]
  (let [sql       (if product_id
                    (str "SELECT a.*, COUNT(ali.id) AS line_count FROM inventory_adjustments a "
                         "JOIN adjustment_line_items ali ON ali.adjustment_id = a.id "
                         "WHERE ali.product_id = ? "
                         "GROUP BY a.id ORDER BY a.adjustment_date DESC")
                    (str "SELECT a.*, COUNT(ali.id) AS line_count FROM inventory_adjustments a "
                         "LEFT JOIN adjustment_line_items ali ON ali.adjustment_id = a.id "
                         "GROUP BY a.id ORDER BY a.adjustment_date DESC"))
        bindings  (if product_id [sql product_id] [sql])
        rows      (jdbc/execute! ds bindings)]
    (json-resp 200 {:items rows})))

(defn get-adjustment
  "GET /api/adjustments/:id — single adjustment with line items + product names."
  [{{:keys [id]} :path-params ds :db}]
  (let [adj   (first (jdbc/execute! ds ["SELECT * FROM inventory_adjustments WHERE id = ?" id]))
        lines (jdbc/execute! ds
                ["SELECT ali.*, p.name AS product_name, p.sku FROM adjustment_line_items ali JOIN products p ON ali.product_id = p.id WHERE ali.adjustment_id = ? ORDER BY p.name"
                 id])]
    (if adj
      (json-resp 200 {:adjustment (assoc adj :line_items lines)})
      (json-resp 404 {:error "Adjustment not found"}))))

(defn create-adjustment
  "POST /api/adjustments — create an adjustment with line items; update inventory atomically."
  [{body :body-params ds :db}]
  (let [lines (:line_items body)]
    (if (or (not lines) (empty? lines))
      (json-resp 400 {:error "At least one line item is required"})
      (try
        (jdbc/with-transaction [tx ds]
          ;; Validate stock for decreases
          (doseq [line lines]
            (when (neg? (:quantity_change line))
              (let [inv (first (jdbc/execute! tx
                                 ["SELECT quantity_on_hand FROM inventory_items WHERE product_id = ?"
                                  (:product_id line)]))
                    current (or (:quantity_on_hand inv) 0)
                    needed  (- (:quantity_change line))]
                (when (< current needed)
                  (throw (ex-info (str "Insufficient stock for product " (:product_id line)
                                       ": have " current ", need " needed)
                                  {:type :insufficient-stock}))))))
          ;; Create adjustment
          (let [adj-id (uuid-str)
                now    (now-str)
                date   (or (:adjustment_date body) now)]
            (jdbc/execute! tx
              ["INSERT INTO inventory_adjustments (id, adjustment_date, reason, note, created_at) VALUES (?, ?, ?, ?, ?)"
               adj-id date (:reason body) (or (:note body) "") now])
            ;; Insert line items + update inventory
            (doseq [line lines]
              (let [ali-id (uuid-str)]
                (jdbc/execute! tx
                  ["INSERT INTO adjustment_line_items (id, adjustment_id, product_id, quantity_change, note) VALUES (?, ?, ?, ?, ?)"
                   ali-id adj-id (:product_id line) (:quantity_change line) (or (:note line) "")])
                (jdbc/execute! tx
                  ["UPDATE inventory_items SET quantity_on_hand = quantity_on_hand + ?, updated_at = ? WHERE product_id = ?"
                   (:quantity_change line) now (:product_id line)])))
            ;; Return created adjustment with its lines
            (let [adj   (first (jdbc/execute! tx ["SELECT * FROM inventory_adjustments WHERE id = ?" adj-id]))
                  lines (jdbc/execute! tx
                          ["SELECT ali.*, p.name AS product_name, p.sku FROM adjustment_line_items ali JOIN products p ON ali.product_id = p.id WHERE ali.adjustment_id = ?"
                           adj-id])]
              (json-resp 201 {:adjustment (assoc adj :line_items lines)}))))
        (catch Exception e
          (let [msg (.getMessage e)
                data (ex-data e)]
            (if (= :insufficient-stock (:type data))
              (json-resp 422 {:error msg})
              (do (println "Error creating adjustment:" msg)
                  (json-resp 500 {:error "Failed to create adjustment"})))))))))
