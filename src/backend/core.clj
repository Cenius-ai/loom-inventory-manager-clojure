(ns backend.core
  "Application entry point: create DB, mount Reitit router for API + HTML pages, start Jetty."
  (:require [reitit.ring :as reitit-ring]
            [ring.adapter.jetty :as jetty]
            [ring.middleware.resource :refer [wrap-resource]]
            [ring.middleware.params :refer [wrap-params]]
            [ring.middleware.keyword-params :refer [wrap-keyword-params]]
            [next.jdbc :as jdbc]
            [next.jdbc.result-set :as rs]
            [backend.db :as db]
            [backend.handler :as h]
            [clojure.string :as str]
            [backend.templates :as tmpl])
  (:gen-class))

(defn wrap-db
  "Middleware: inject the datasource into every request under :db key."
  [handler ds]
  (fn [request]
    (handler (assoc request :db ds))))

;; ── Page handlers ────────────────────────────────────────

(defn page-dashboard
  "GET / — Inventory dashboard page."
  [{ds :db}]
  (let [items (jdbc/execute! ds ["SELECT i.id, i.product_id, i.warehouse_location, i.quantity_on_hand, i.reorder_threshold, i.updated_at, p.name AS product_name, p.sku, p.description, p.category
                                   FROM inventory_items i JOIN products p ON i.product_id = p.id
                                   ORDER BY p.name"] {:builder-fn rs/as-unqualified-maps})]
    {:status 200
     :headers {"Content-Type" "text/html; charset=utf-8"}
     :body (tmpl/dashboard-page items)}))

(defn page-products
  "GET /products — Product list with create form."
  [{ds :db}]
  (let [prods (jdbc/execute! ds ["SELECT * FROM products WHERE sku NOT LIKE 'DELETED-%' ORDER BY name"] {:builder-fn rs/as-unqualified-maps})]
    {:status 200
     :headers {"Content-Type" "text/html; charset=utf-8"}
     :body (tmpl/products-page prods)}))

(defn page-product-detail
  "GET /products/:id — Product detail view."
  [{{:keys [id]} :path-params ds :db}]
  (let [product (first (jdbc/execute! ds ["SELECT * FROM products WHERE id = ?" id]))
        inv     (first (jdbc/execute! ds ["SELECT * FROM inventory_items WHERE product_id = ?" id]))]
    (if product
      {:status 200
       :headers {"Content-Type" "text/html; charset=utf-8"}
       :body (tmpl/product-detail-page product inv)}
      {:status 404
       :headers {"Content-Type" "text/html; charset=utf-8"}
       :body (tmpl/base-page "/" "Not Found"
               [:div {:class "py-20 text-center"}
                [:h1 {:class "text-4xl font-heading font-bold text-muted-foreground mb-4"} "404"]
                [:p {:class "text-muted-foreground font-body"} "Product not found."]
                [:a {:href "/products" :class "inline-block mt-4 text-accent hover:underline font-body"} "← Back to Products"]])})))

(defn page-product-edit
  "GET /products/:id/edit — Edit product form."
  [{{:keys [id]} :path-params ds :db}]
  (let [product (first (jdbc/execute! ds ["SELECT * FROM products WHERE id = ?" id]))
        inv     (first (jdbc/execute! ds ["SELECT * FROM inventory_items WHERE product_id = ?" id]))]
    (if product
      {:status 200
       :headers {"Content-Type" "text/html; charset=utf-8"}
       :body (tmpl/edit-product-page product inv)}
      {:status 404
       :headers {"Content-Type" "text/html; charset=utf-8"}
       :body (tmpl/base-page "/" "Not Found"
               [:div {:class "py-20 text-center"}
                [:h1 {:class "text-4xl font-heading font-bold text-muted-foreground mb-4"} "404"]
                [:p {:class "text-muted-foreground font-body"} "Product not found."]])})))

(defn page-adjustments
  "GET /adjustments — Adjustment history with create form."
  [{ds :db}]
  (let [adjs  (jdbc/execute! ds
                ["SELECT a.*, COUNT(ali.id) AS line_count FROM inventory_adjustments a
                  LEFT JOIN adjustment_line_items ali ON ali.adjustment_id = a.id
                  GROUP BY a.id ORDER BY a.adjustment_date DESC"] {:builder-fn rs/as-unqualified-maps})
        prods (jdbc/execute! ds ["SELECT * FROM products WHERE sku NOT LIKE 'DELETED-%' ORDER BY name"] {:builder-fn rs/as-unqualified-maps})]
    {:status 200
     :headers {"Content-Type" "text/html; charset=utf-8"}
     :body (tmpl/adjustments-page adjs prods)}))

(defn page-adjustment-detail
  "GET /adjustments/:id — Adjustment detail view."
  [{{:keys [id]} :path-params ds :db}]
  (let [adj   (first (jdbc/execute! ds ["SELECT * FROM inventory_adjustments WHERE id = ?" id]))
        lines (when adj
                (jdbc/execute! ds
                  ["SELECT ali.id, ali.adjustment_id, ali.product_id, ali.quantity_change, ali.note, p.name AS product_name, p.sku FROM adjustment_line_items ali JOIN products p ON ali.product_id = p.id WHERE ali.adjustment_id = ? ORDER BY p.name" id]))]
    (if adj
      {:status 200
       :headers {"Content-Type" "text/html; charset=utf-8"}
       :body (tmpl/adjustment-detail-page adj (or lines []))}
      {:status 404
       :headers {"Content-Type" "text/html; charset=utf-8"}
       :body (tmpl/base-page "/" "Not Found"
               [:div {:class "py-20 text-center"}
                [:h1 {:class "text-4xl font-heading font-bold text-muted-foreground mb-4"} "404"]
                [:p {:class "text-muted-foreground font-body"} "Adjustment not found."]
                [:a {:href "/adjustments" :class "inline-block mt-4 text-accent hover:underline font-body"} "← Back to Adjustments"]])})))

(defn page-not-found
  "Generic 404 page."
  [_]
  {:status 404
   :headers {"Content-Type" "text/html; charset=utf-8"}
   :body (tmpl/base-page "/" "Not Found"
           [:div {:class "py-20 text-center"}
            [:h1 {:class "text-4xl font-heading font-bold text-muted-foreground mb-4"} "404"]
            [:p {:class "text-muted-foreground font-body"} "This page does not exist."]
            [:a {:href "/" :class "inline-block mt-4 text-accent hover:underline font-body"} "← Go to Dashboard"]])})

;; ── Router ───────────────────────────────────────────────

(defn app-routes
  "Build the Reitit ring handler with all routes (API + pages)."
  []
  (reitit-ring/ring-handler
    (reitit-ring/router
      [;; ── Page routes ──
       ["/"                     {:get page-dashboard}]
       ["/products"             {:get page-products}]
       ["/products/:id"         {:get page-product-detail}]
       ["/products/:id/edit"    {:get page-product-edit}]
       ["/adjustments"          {:get page-adjustments}]
       ["/adjustments/:id"      {:get page-adjustment-detail}]

       ;; ── API routes ──
       ["/api/inventory"        {:get h/get-inventory}]
       ["/api/products"         {:get  h/get-products
                                 :post (fn [req] (h/create-product (assoc req :body-params (h/read-json-body req))))}]
       ["/api/products/:id"     {:get    h/get-product
                                 :put    (fn [req] (h/update-product (assoc req :body-params (h/read-json-body req))))
                                 :delete h/delete-product}]
       ["/api/adjustments"      {:get  h/get-adjustments
                                 :post (fn [req] (h/create-adjustment (assoc req :body-params (h/read-json-body req))))}]
       ["/api/adjustments/:id"  {:get h/get-adjustment}]])
    (reitit-ring/create-default-handler
      {:not-found (fn [req]
                    (if (str/starts-with? (:uri req) "/api")
                      {:status 404 :headers {"Content-Type" "application/json"}
                       :body "{\"error\":\"Not found\"}"}
                      (page-not-found req)))})))

(defn app
  "Create the full Ring application stack with middleware."
  [ds]
  (-> (app-routes)
      (wrap-db ds)
      (wrap-keyword-params)
      (wrap-params)
      (wrap-resource "public")))

(defn -main
  "Entry point: init DB, start Jetty on 0.0.0.0:3000 (or $PORT)."
  [& _args]
  (let [ds   (db/datasource)
        _    (db/init! ds)
        port (try (Integer/parseInt (or (System/getenv "PORT") "3000"))
                  (catch Exception _ 3000))]
    (println "Loom inventory manager starting…")
    (println "Database initialized, tables + seed ready.")
    (println (str "Listening on 0.0.0.0:" port))
    (jetty/run-jetty (app ds) {:host "0.0.0.0" :port port :join? true})))
