(ns backend.templates
  "Hiccup HTML templates. Component functions use explicit calls, not vectors."
  (:require [hiccup.page :as page]
            [hiccup.core :refer [html]]
            [clojure.string :as str]))

;; ── Icons ────────────────────────────────────────────────

(def icon-paths
  {:dashboard   "M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6"
   :products    "M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4"
   :adjustments "M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2"
   :sun         "M12 1v2m0 18v2M4.22 4.22l1.42 1.42m12.72 12.72l1.42 1.42M1 12h2m18 0h2M4.22 19.78l1.42-1.42M18.36 5.64l1.42-1.42M12 5a7 7 0 100 14 7 7 0 000-14z"
   :moon        "M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"
   :search      "M11 19a8 8 0 100-16 8 8 0 000 16zm0 0l4.35 4.35"
   :plus        "M12 5v14m-7-7h14"
   :chevron-left "M15 18l-6-6 6-6"
   :alert       "M10.29 3.86L1.82 18a2 2 0 001.71 3h16.94a2 2 0 001.71-3L13.71 3.86a2 2 0 00-3.42 0zM12 9v4m0 4h.01"
   :x           "M18 6L6 18M6 6l12 12"
   :hamburger   "M4 6h16M4 12h16M4 18h16"})

(defn icon
  ([name] (icon name 18))
  ([name size]
   [:svg {:xmlns "http://www.w3.org/2000/svg" :width size :height size
          :viewBox "0 0 24 24" :fill "none" :stroke "currentColor"
          :stroke-width "2" :stroke-linecap "round" :stroke-linejoin "round"
          :style {:flex-shrink "0"}}
    [:path {:d (get icon-paths name)}]]))

;; ── Layout components ────────────────────────────────────

(defn nav-link [href label icon-name current-path]
  (let [active? (= href current-path)]
    [:a {:href href
         :class (str "flex items-center gap-3 px-4 py-3 rounded-lg text-sm font-medium font-body "
                     "transition-colors duration-150 no-underline "
                     (if active?
                       "bg-accent text-on-accent"
                       "text-foreground hover:bg-muted hover:text-foreground"))}
     (icon icon-name 18)
     [:span label]]))

(defn left-panel [current-path]
  [:aside {:id "left-panel"
           :class "fixed inset-y-0 left-0 z-40 w-72 bg-card border-r border-border flex flex-col transition-transform duration-300 ease-in-out lg:translate-x-0 lg:static lg:z-auto -translate-x-full"}
   [:div {:class "px-6 pt-8 pb-4"}
    [:a {:href "/" :class "no-underline"}
     [:h1 {:class "text-2xl font-heading font-bold text-foreground tracking-tight"}
      "Loom" [:span {:class "inline-block ml-1 text-accent font-heading"} "⏣"]]]
    [:p {:class "text-xs text-muted-foreground font-body mt-1"} "Inventory & Warehouse Manager"]]
   [:nav {:class "flex-1 px-4 space-y-1 mt-2"}
    (nav-link "/" "Dashboard" :dashboard current-path)
    (nav-link "/products" "Products" :products current-path)
    (nav-link "/adjustments" "Adjustments" :adjustments current-path)]
   [:div {:class "px-4 py-4 border-t border-border space-y-3"}
    [:div {:class "flex items-center justify-between"}
     [:span {:class "text-xs text-muted-foreground font-body"} "Theme"]
     [:button {:id "theme-toggle-btn"
               :class "relative inline-flex items-center justify-center w-10 h-10 rounded-lg border border-border hover:bg-muted active:scale-y-90 transition-all duration-90 focus-visible:ring-2 focus-visible:ring-ring focus-visible:outline-none"
               :aria-label "Toggle theme" :onclick "Loom.toggleTheme()"}
      [:span {:class "light-icon"} (icon :moon 18)]
      [:span {:class "dark-icon hidden"} (icon :sun 18)]]]
    [:p {:class "text-[10px] text-muted-foreground font-body leading-relaxed"}
     "Loom v1.0 · All adjustments are atomic and validated."]]])

(defn mobile-header []
  [:header {:class "lg:hidden flex items-center justify-between px-4 py-3 bg-card border-b border-border sticky top-0 z-30"}
   [:button {:id "mobile-menu-btn" :class "p-2 rounded-lg hover:bg-muted focus-visible:ring-2 focus-visible:ring-ring"
             :aria-label "Open navigation" :onclick "Loom.toggleNav()"}
    (icon :hamburger 22)]
   [:span {:class "text-lg font-heading font-bold text-foreground"} "Loom ⏣"]
   [:button {:id "theme-toggle-btn-mobile" :class "p-2 rounded-lg hover:bg-muted focus-visible:ring-2 focus-visible:ring-ring"
             :aria-label "Toggle theme" :onclick "Loom.toggleTheme()"}
    [:span {:class "light-icon"} (icon :moon 18)]
    [:span {:class "dark-icon hidden"} (icon :sun 18)]]])

(defn base-page [current-path title content]
  (page/html5
    {:lang "en"}
    [:head
     [:meta {:charset "UTF-8"}]
     [:meta {:name "viewport" :content "width=device-width, initial-scale=1.0"}]
     [:title (str title " — Loom")]
     [:link {:rel "stylesheet" :href "/css/tailwind.css"}]
     [:script {:src "/js/app.js" :defer true}]]
    [:body {:class "bg-background text-foreground font-body antialiased"}
     [:div {:id "nav-overlay" :class "fixed inset-0 bg-black/30 z-30 lg:hidden hidden" :onclick "Loom.closeNav()"}]
     [:div {:class "lg:flex lg:min-h-screen"}
      (left-panel current-path)
      [:main {:class "flex-1 min-h-screen overflow-y-auto"}
       (mobile-header)
       [:div {:class "p-4 md:p-6 lg:p-8 max-w-5xl mx-auto"} content]]]]))

;; ── Shared UI ────────────────────────────────────────────

(defn status-pill [qty threshold]
  (let [q (or qty 0) t (or threshold 0)
        out? (zero? q)
        low? (<= q t)
        label (cond out? "Out of Stock" low? "Low Stock" :else "In Stock")
        color (cond out? "bg-destructive/15 text-destructive border-destructive/30"
                    low? "bg-yellow-100 text-yellow-800 border-yellow-300 dark:bg-yellow-900/30 dark:text-yellow-300 dark:border-yellow-700"
                    :else "bg-emerald-100 text-emerald-800 border-emerald-300 dark:bg-emerald-900/30 dark:text-emerald-300 dark:border-emerald-700")]
    [:span {:class (str "inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium border " color)} label]))

(defn qty-badge [n]
  (let [n (or n 0) pos? (pos? n) sign (if pos? "+" "")
        color (if pos? "text-emerald-600 bg-emerald-100 dark:text-emerald-400 dark:bg-emerald-900/30"
                      "text-red-600 bg-red-100 dark:text-red-400 dark:bg-red-900/30")]
    [:span {:class (str "inline-flex items-center tabular-nums px-2 py-0.5 rounded text-xs font-semibold font-body " color)}
     (str sign n)]))

(defn format-date [s]
  (try
    (let [fmt (java.time.format.DateTimeFormatter/ofPattern "MMM d, yyyy h:mm a")
          instant (java.time.Instant/parse s)
          zdt (.atZone instant (java.time.ZoneId/of "UTC"))]
      (.format zdt fmt))
    (catch Exception _ s)))

;; ── Page: Dashboard ──────────────────────────────────────

(defn dashboard-page [items]
  (let [total-qty (reduce + 0 (map #(or (:quantity_on_hand %) 0) items))
        sku-count (count items)
        low-stock (filter #(let [q (or (:quantity_on_hand %) 0) t (or (:reorder_threshold %) 0)] (<= q t)) items)
        out-stock (filter #(zero? (or (:quantity_on_hand %) 0)) items)
        cats      (distinct (map :category items))]
    (base-page "/" "Dashboard"
      [:div
       [:div {:class "mb-8"}
        [:h2 {:class "text-2xl font-heading font-bold text-foreground mb-2"}
         "Inventory " [:span {:class "highlight-slab"} "Dashboard"]]
        [:p {:class "text-sm text-muted-foreground font-body"} "Real-time stock levels across all warehouse locations."]]
       ;; Stat cards
       [:div {:class "grid grid-cols-2 md:grid-cols-4 gap-4 mb-8"}
        [:div {:class "bg-card border border-border rounded-lg p-5 flex flex-col gap-1"}
         [:span {:class "text-xs text-muted-foreground font-body uppercase tracking-wider"} "Total SKUs"]
         [:span {:class "text-3xl font-heading font-bold text-foreground"} sku-count]
         [:span {:class "text-xs text-muted-foreground font-body"} "products tracked"]]
        [:div {:class "bg-card border border-border rounded-lg p-5 flex flex-col gap-1"}
         [:span {:class "text-xs text-muted-foreground font-body uppercase tracking-wider"} "Total Units"]
         [:span {:class "text-3xl font-heading font-bold text-accent"} total-qty]
         [:span {:class "text-xs text-muted-foreground font-body"} "across all warehouses"]]
        [:div {:class "bg-card border border-border rounded-lg p-5 flex flex-col gap-1"}
         [:span {:class "text-xs text-muted-foreground font-body uppercase tracking-wider"} "Low Stock"]
         [:span {:class "text-3xl font-heading font-bold text-yellow-600"} (count low-stock)]
         [:span {:class "text-xs text-muted-foreground font-body"} "below threshold"]]
        [:div {:class "bg-card border border-border rounded-lg p-5 flex flex-col gap-1"}
         [:span {:class "text-xs text-muted-foreground font-body uppercase tracking-wider"} "Out of Stock"]
         [:span {:class "text-3xl font-heading font-bold text-destructive"} (count out-stock)]
         [:span {:class "text-xs text-muted-foreground font-body"} "need reorder"]]]
       ;; Low stock alert
       (when (seq low-stock)
         [:div {:class "mb-6 p-4 bg-yellow-50 border border-yellow-200 rounded-lg dark:bg-yellow-900/20 dark:border-yellow-800"}
          [:p {:class "text-sm font-body font-semibold text-yellow-800 dark:text-yellow-300 flex items-center gap-2"}
           (icon :alert 16)
           (str (count low-stock) " item" (when (> (count low-stock) 1) "s") " below reorder threshold")]])
       ;; Search + filter
       [:div {:class "flex flex-col sm:flex-row gap-3 mb-6"}
        [:div {:class "relative flex-1"}
         [:span {:class "absolute left-3 top-1/2 -translate-y-1/2 text-muted-foreground"} (icon :search 16)]
         [:input {:id "inventory-search" :type "text" :placeholder "Search by name, SKU, or category…"
                  :onkeyup "Loom.filterInventory()"
                  :class "w-full pl-10 pr-4 py-2.5 bg-card border border-border rounded-lg text-sm font-body text-foreground placeholder:text-muted-foreground focus:outline-none focus:ring-2 focus:ring-ring focus:border-ring transition-shadow"}]]
        [:select {:id "category-filter" :onchange "Loom.filterInventory()"
                  :class "px-3 py-2.5 bg-card border border-border rounded-lg text-sm font-body text-foreground focus:outline-none focus:ring-2 focus:ring-ring min-w-[140px]"}
         [:option {:value ""} "All Categories"]
         (for [c cats] [:option {:value c} c])]]
       ;; Table
       [:div {:class "overflow-x-auto border border-border rounded-lg"}
        [:table {:class "w-full text-sm"}
         [:thead
          [:tr {:class "bg-muted/50 border-b border-border"}
           [:th {:class "text-left px-4 py-3 font-body font-semibold text-xs uppercase tracking-wider text-muted-foreground"} "Product"]
           [:th {:class "text-left px-4 py-3 font-body font-semibold text-xs uppercase tracking-wider text-muted-foreground hidden sm:table-cell"} "SKU"]
           [:th {:class "text-left px-4 py-3 font-body font-semibold text-xs uppercase tracking-wider text-muted-foreground hidden md:table-cell"} "Category"]
           [:th {:class "text-left px-4 py-3 font-body font-semibold text-xs uppercase tracking-wider text-muted-foreground hidden md:table-cell"} "Location"]
           [:th {:class "text-right px-4 py-3 font-body font-semibold text-xs uppercase tracking-wider text-muted-foreground"} "Qty"]
           [:th {:class "text-center px-4 py-3 font-body font-semibold text-xs uppercase tracking-wider text-muted-foreground hidden sm:table-cell"} "Status"]]]
         [:tbody {:class "divide-y divide-border"}
          (for [item items]
            (let [q (or (:quantity_on_hand item) 0) t (or (:reorder_threshold item) 0)]
              [:tr {:key (:id item)
                    :class (str "inventory-row hover:bg-muted/30 transition-colors " (when (<= q t) "bg-destructive/5"))
                    :data-search (str/lower-case (str (:product_name item) " " (:sku item) " " (:category item)))
                    :data-category (:category item)}
               [:td {:class "px-4 py-3 font-body font-medium text-foreground"} (:product_name item)]
               [:td {:class "px-4 py-3 font-body text-muted-foreground hidden sm:table-cell font-mono text-xs"} (:sku item)]
               [:td {:class "px-4 py-3 font-body text-muted-foreground hidden md:table-cell"} (:category item)]
               [:td {:class "px-4 py-3 font-body text-muted-foreground hidden md:table-cell font-mono text-xs"} (:warehouse_location item)]
               [:td {:class (str "px-4 py-3 text-right font-body tabular-nums font-semibold "
                                 (cond (zero? q) "text-destructive" (<= q t) "text-yellow-600 dark:text-yellow-400" :else "text-foreground"))}
                q]
               [:td {:class "px-4 py-3 text-center hidden sm:table-cell"} (status-pill q t)]]))]]]])))

;; ── Page: Products List ──────────────────────────────────

(defn products-page [prods]
  (base-page "/products" "Products"
    [:div
     [:div {:class "flex items-center justify-between mb-8 flex-wrap gap-3"}
      [:div
       [:h2 {:class "text-2xl font-heading font-bold text-foreground mb-1"} "Product " [:span {:class "highlight-slab"} "Catalog"]]
       [:p {:class "text-sm text-muted-foreground font-body"} (str (count prods) " products")]]
      [:button {:id "show-create-form-btn"
                :class "inline-flex items-center gap-2 px-4 py-2.5 rounded-lg bg-accent text-on-accent font-body font-semibold text-sm active:scale-y-90 transition-all duration-90 hover:brightness-110 focus-visible:ring-2 focus-visible:ring-ring focus-visible:outline-none"
                :onclick "Loom.showCreateForm()"}
       (icon :plus 16) "New Product"]]
     ;; Create form
     [:div {:id "create-product-form" :class "hidden mb-8 p-6 bg-card border border-border rounded-lg"}
      [:h3 {:class "text-lg font-heading font-semibold text-foreground mb-4"} "Create New Product"]
      [:form {:id "product-form" :onsubmit "Loom.createProduct(event)"}
       [:div {:class "grid grid-cols-1 md:grid-cols-2 gap-x-6"}
        [:div {:class "mb-4"}
         [:label {:class "block text-sm font-body font-medium text-foreground mb-1.5"} "Product Name *"]
         [:input {:type "text" :name "name" :required true :placeholder "e.g. Ergonomic Desk Chair"
                  :class "w-full px-3 py-2.5 bg-card border border-border rounded-lg text-sm font-body text-foreground placeholder:text-muted-foreground focus:outline-none focus:ring-2 focus:ring-ring transition-shadow"}]]
        [:div {:class "mb-4"}
         [:label {:class "block text-sm font-body font-medium text-foreground mb-1.5"} "SKU *"]
         [:input {:type "text" :name "sku" :required true :placeholder "e.g. CHR-1001"
                  :class "w-full px-3 py-2.5 bg-card border border-border rounded-lg text-sm font-body text-foreground placeholder:text-muted-foreground focus:outline-none focus:ring-2 focus:ring-ring transition-shadow"}]]]
       [:div {:class "grid grid-cols-1 md:grid-cols-2 gap-x-6"}
        [:div {:class "mb-4"}
         [:label {:class "block text-sm font-body font-medium text-foreground mb-1.5"} "Category"]
         [:select {:name "category" :class "w-full px-3 py-2.5 bg-card border border-border rounded-lg text-sm font-body text-foreground focus:outline-none focus:ring-2 focus:ring-ring"}
          (for [c ["Furniture" "Electronics" "Storage" "Office Supplies" "General"]] [:option {:value c} c])]]
        [:div {:class "mb-4"}
         [:label {:class "block text-sm font-body font-medium text-foreground mb-1.5"} "Warehouse Location"]
         [:input {:type "text" :name "warehouse_location" :placeholder "e.g. A-12-03"
                  :class "w-full px-3 py-2.5 bg-card border border-border rounded-lg text-sm font-body text-foreground placeholder:text-muted-foreground focus:outline-none focus:ring-2 focus:ring-ring transition-shadow"}]]]
       [:div {:class "mb-4"}
        [:label {:class "block text-sm font-body font-medium text-foreground mb-1.5"} "Description"]
        [:textarea {:name "description" :rows 3 :placeholder "Brief product description…"
                    :class "w-full px-3 py-2.5 bg-card border border-border rounded-lg text-sm font-body text-foreground placeholder:text-muted-foreground focus:outline-none focus:ring-2 focus:ring-ring transition-shadow resize-y"}]]
       [:div {:class "grid grid-cols-1 md:grid-cols-2 gap-x-6"}
        [:div {:class "mb-4"}
         [:label {:class "block text-sm font-body font-medium text-foreground mb-1.5"} "Initial Quantity"]
         [:input {:type "number" :name "quantity_on_hand" :value "0"
                  :class "w-full px-3 py-2.5 bg-card border border-border rounded-lg text-sm font-body text-foreground focus:outline-none focus:ring-2 focus:ring-ring"}]]
        [:div {:class "mb-4"}
         [:label {:class "block text-sm font-body font-medium text-foreground mb-1.5"} "Reorder Threshold"]
         [:input {:type "number" :name "reorder_threshold" :value "10"
                  :class "w-full px-3 py-2.5 bg-card border border-border rounded-lg text-sm font-body text-foreground focus:outline-none focus:ring-2 focus:ring-ring"}]]]
       [:div {:class "flex items-center gap-3 pt-2"}
        [:button {:type "submit" :class "inline-flex items-center gap-2 px-5 py-2.5 rounded-lg bg-accent text-on-accent font-body font-semibold text-sm active:scale-y-90 transition-all duration-90 hover:brightness-110 focus-visible:ring-2 focus-visible:ring-ring focus-visible:outline-none"}
         "Create Product"]
        [:button {:type "button" :onclick "Loom.hideCreateForm()"
                  :class "px-5 py-2.5 rounded-lg font-body font-medium text-sm text-foreground border border-border hover:bg-muted transition-colors duration-150 active:scale-y-90 focus-visible:ring-2 focus-visible:ring-ring focus-visible:outline-none"}
         "Cancel"]]]]
     ;; Product table
     [:div {:class "overflow-x-auto border border-border rounded-lg"}
      [:table {:class "w-full text-sm"}
       [:thead
        [:tr {:class "bg-muted/50 border-b border-border"}
         [:th {:class "text-left px-4 py-3 font-body font-semibold text-xs uppercase tracking-wider text-muted-foreground"} "Name"]
         [:th {:class "text-left px-4 py-3 font-body font-semibold text-xs uppercase tracking-wider text-muted-foreground hidden sm:table-cell"} "SKU"]
         [:th {:class "text-left px-4 py-3 font-body font-semibold text-xs uppercase tracking-wider text-muted-foreground hidden md:table-cell"} "Category"]
         [:th {:class "text-center px-4 py-3 font-body font-semibold text-xs uppercase tracking-wider text-muted-foreground w-20"} ""]]]
       [:tbody {:class "divide-y divide-border"}
        (for [p prods]
          [:tr {:key (:id p) :class "hover:bg-muted/30 transition-colors cursor-pointer"
                :onclick (str "window.location='/products/" (:id p) "'")}
           [:td {:class "px-4 py-3 font-body font-medium text-foreground"} (:name p)]
           [:td {:class "px-4 py-3 font-body text-muted-foreground hidden sm:table-cell font-mono text-xs"} (:sku p)]
           [:td {:class "px-4 py-3 font-body text-muted-foreground hidden md:table-cell"} (:category p)]
           [:td {:class "px-4 py-3 text-center"}
            [:a {:href (str "/products/" (:id p))
                 :class "text-xs font-body text-accent hover:underline focus:outline-none focus-visible:ring-2 focus-visible:ring-ring rounded px-2 py-1"}
             "Edit"]]])]]]]))

;; ── Page: Product Detail ─────────────────────────────────

(defn product-detail-page [product inventory]
  (let [inv (or inventory {})]
    (base-page (str "/products/" (:id product)) (:name product)
      [:div
       [:div {:class "flex items-center gap-3 mb-8"}
        [:a {:href "/products" :class "p-2 rounded-lg hover:bg-muted transition-colors focus-visible:ring-2 focus-visible:ring-ring"}
         (icon :chevron-left 18)]
        [:h2 {:class "text-2xl font-heading font-bold text-foreground"} (:name product)]]
       [:div {:class "bg-card border border-border rounded-lg divide-y divide-border"}
        [:div {:class "p-6"}
         [:div {:class "flex items-start justify-between flex-wrap gap-3"}
          [:div
           [:span {:class "inline-block px-2.5 py-0.5 rounded-full text-xs font-medium bg-accent/15 text-accent border border-accent/30 mb-3"} (:category product)]
           [:p {:class "text-muted-foreground font-body text-sm leading-relaxed max-w-prose"} (:description product)]]
          [:div {:class "flex items-center gap-3"}
           [:a {:href (str "/products/" (:id product) "/edit")
                :class "inline-flex items-center gap-2 px-4 py-2 rounded-lg bg-accent text-on-accent font-body font-semibold text-sm active:scale-y-90 transition-all duration-90 hover:brightness-110 focus-visible:ring-2 focus-visible:ring-ring focus-visible:outline-none"}
            "Edit Product"]
           [:button {:id "delete-product-btn" :data-id (:id product) :onclick "Loom.deleteProduct(this)"
                     :class "inline-flex items-center gap-2 px-4 py-2 rounded-lg border border-destructive text-destructive font-body font-medium text-sm active:scale-y-90 transition-all duration-90 hover:bg-destructive/10 focus-visible:ring-2 focus-visible:ring-ring focus-visible:outline-none"}
            "Delete"]]]]
        [:div {:class "p-6 grid grid-cols-2 md:grid-cols-4 gap-4"}
         [:div [:span {:class "text-xs text-muted-foreground font-body uppercase tracking-wider block mb-1"} "SKU"]
          [:span {:class "text-sm font-mono font-medium text-foreground"} (:sku product)]]
         [:div [:span {:class "text-xs text-muted-foreground font-body uppercase tracking-wider block mb-1"} "Location"]
          [:span {:class "text-sm font-mono font-medium text-foreground"} (:warehouse_location inv "—")]]
         [:div [:span {:class "text-xs text-muted-foreground font-body uppercase tracking-wider block mb-1"} "Qty on Hand"]
          [:span {:class "text-2xl font-heading font-bold text-foreground tabular-nums"} (:quantity_on_hand inv 0)]]
         [:div [:span {:class "text-xs text-muted-foreground font-body uppercase tracking-wider block mb-1"} "Reorder At"]
          [:span {:class "text-sm font-medium text-foreground tabular-nums"} (:reorder_threshold inv 10)]]
         [:div [:span {:class "text-xs text-muted-foreground font-body uppercase tracking-wider block mb-1"} "Created"]
          [:span {:class "text-sm text-muted-foreground font-body"} (or (:created_at product) "—")]]
         [:div [:span {:class "text-xs text-muted-foreground font-body uppercase tracking-wider block mb-1"} "Updated"]
          [:span {:class "text-sm text-muted-foreground font-body"} (or (:updated_at inv) (:updated_at product) "—")]]]]])))

;; ── Page: Edit Product ───────────────────────────────────

(defn edit-product-page [product inventory]
  (let [inv (or inventory {})]
    (base-page (str "/products/" (:id product) "/edit") (str "Edit " (:name product))
      [:div
       [:div {:class "flex items-center gap-3 mb-8"}
        [:a {:href (str "/products/" (:id product)) :class "p-2 rounded-lg hover:bg-muted transition-colors"}
         (icon :chevron-left 18)]
        [:h2 {:class "text-2xl font-heading font-bold text-foreground"} "Edit " (:name product)]]
       [:div {:class "bg-card border border-border rounded-lg p-6"}
        [:form {:id "edit-product-form" :onsubmit "Loom.updateProduct(event)"}
         [:input {:type "hidden" :name "id" :value (:id product)}]
         [:div {:class "grid grid-cols-1 md:grid-cols-2 gap-x-6"}
          [:div {:class "mb-4"}
           [:label {:class "block text-sm font-body font-medium text-foreground mb-1.5"} "Product Name *"]
           [:input {:type "text" :name "name" :value (:name product) :required true
                    :class "w-full px-3 py-2.5 bg-card border border-border rounded-lg text-sm font-body text-foreground focus:outline-none focus:ring-2 focus:ring-ring"}]]
          [:div {:class "mb-4"}
           [:label {:class "block text-sm font-body font-medium text-foreground mb-1.5"} "SKU *"]
           [:input {:type "text" :name "sku" :value (:sku product) :required true
                    :class "w-full px-3 py-2.5 bg-card border border-border rounded-lg text-sm font-body text-foreground focus:outline-none focus:ring-2 focus:ring-ring"}]]]
         [:div {:class "grid grid-cols-1 md:grid-cols-2 gap-x-6"}
          [:div {:class "mb-4"}
           [:label {:class "block text-sm font-body font-medium text-foreground mb-1.5"} "Category"]
           [:select {:name "category" :class "w-full px-3 py-2.5 bg-card border border-border rounded-lg text-sm font-body text-foreground focus:outline-none focus:ring-2 focus:ring-ring"}
            (for [c ["Furniture" "Electronics" "Storage" "Office Supplies" "General"]]
              [:option {:value c :selected (= c (:category product))} c])]]
          [:div {:class "mb-4"}
           [:label {:class "block text-sm font-body font-medium text-foreground mb-1.5"} "Warehouse Location"]
           [:input {:type "text" :name "warehouse_location" :value (:warehouse_location inv "")
                    :class "w-full px-3 py-2.5 bg-card border border-border rounded-lg text-sm font-body text-foreground focus:outline-none focus:ring-2 focus:ring-ring"}]]]
         [:div {:class "mb-4"}
          [:label {:class "block text-sm font-body font-medium text-foreground mb-1.5"} "Description"]
          [:textarea {:name "description" :rows 3
                      :class "w-full px-3 py-2.5 bg-card border border-border rounded-lg text-sm font-body text-foreground focus:outline-none focus:ring-2 focus:ring-ring resize-y"}
           (:description product)]]
         [:div {:class "grid grid-cols-1 md:grid-cols-2 gap-x-6"}
          [:div {:class "mb-4"}
           [:label {:class "block text-sm font-body font-medium text-foreground mb-1.5"} "Quantity on Hand"]
           [:input {:type "number" :name "quantity_on_hand" :value (:quantity_on_hand inv 0)
                    :class "w-full px-3 py-2.5 bg-card border border-border rounded-lg text-sm font-body text-foreground focus:outline-none focus:ring-2 focus:ring-ring"}]]
          [:div {:class "mb-4"}
           [:label {:class "block text-sm font-body font-medium text-foreground mb-1.5"} "Reorder Threshold"]
           [:input {:type "number" :name "reorder_threshold" :value (:reorder_threshold inv 10)
                    :class "w-full px-3 py-2.5 bg-card border border-border rounded-lg text-sm font-body text-foreground focus:outline-none focus:ring-2 focus:ring-ring"}]]]
         [:div {:class "flex items-center gap-3 pt-2"}
          [:button {:type "submit" :class "inline-flex items-center gap-2 px-5 py-2.5 rounded-lg bg-accent text-on-accent font-body font-semibold text-sm active:scale-y-90 transition-all duration-90 hover:brightness-110 focus-visible:ring-2 focus-visible:ring-ring focus-visible:outline-none"}
           "Update Product"]
          [:a {:href (str "/products/" (:id product))
               :class "px-5 py-2.5 rounded-lg font-body font-medium text-sm text-foreground border border-border hover:bg-muted transition-colors duration-150 active:scale-y-90 focus-visible:ring-2 focus-visible:ring-ring focus-visible:outline-none"}
           "Cancel"]]]]])))

;; ── Page: Adjustments ────────────────────────────────────

(defn adjustments-page [adjs products]
  (base-page "/adjustments" "Adjustments"
    [:div
     [:div {:class "flex items-center justify-between mb-8 flex-wrap gap-3"}
      [:div
       [:h2 {:class "text-2xl font-heading font-bold text-foreground mb-1"} "Adjustment " [:span {:class "highlight-slab"} "History"]]
       [:p {:class "text-sm text-muted-foreground font-body"} (str (count adjs) " adjustments recorded")]]
      [:button {:id "show-adj-form-btn"
                :class "inline-flex items-center gap-2 px-4 py-2.5 rounded-lg bg-accent text-on-accent font-body font-semibold text-sm active:scale-y-90 transition-all duration-90 hover:brightness-110 focus-visible:ring-2 focus-visible:ring-ring focus-visible:outline-none"
                :onclick "Loom.showAdjustmentForm()"}
       (icon :plus 16) "New Adjustment"]]
     ;; New adjustment form
     [:div {:id "new-adjustment-form" :class "hidden mb-8 p-6 bg-card border border-border rounded-lg"}
      [:h3 {:class "text-lg font-heading font-semibold text-foreground mb-4"} "New Adjustment"]
      [:form {:id "adj-form" :onsubmit "Loom.createAdjustment(event)"}
       [:div {:class "grid grid-cols-1 md:grid-cols-2 gap-x-6 mb-4"}
        [:div
         [:label {:class "block text-sm font-body font-medium text-foreground mb-1.5"} "Reason *"]
         [:select {:name "reason" :required true
                   :class "w-full px-3 py-2.5 bg-card border border-border rounded-lg text-sm font-body text-foreground focus:outline-none focus:ring-2 focus:ring-ring"}
          [:option {:value "" :disabled true} "Select a reason…"]
          (for [r ["Initial stock count" "Customer shipment" "Customer return" "Supplier restock" "Damaged in transit" "Cycle count correction" "Warehouse re-org" "Quality control reject" "Other"]]
            [:option {:value r} r])]]
        [:div
         [:label {:class "block text-sm font-body font-medium text-foreground mb-1.5"} "Note"]
         [:input {:type "text" :name "note" :placeholder "e.g. Order #ORD-#### or PO reference"
                  :class "w-full px-3 py-2.5 bg-card border border-border rounded-lg text-sm font-body text-foreground placeholder:text-muted-foreground focus:outline-none focus:ring-2 focus:ring-ring"}]]]
       [:div {:class "mb-4"}
        [:div {:class "flex items-center justify-between mb-2"}
         [:label {:class "text-sm font-body font-medium text-foreground"} "Line Items *"]
         [:button {:type "button" :onclick "Loom.addLineItem()"
                   :class "text-xs font-body text-accent hover:underline flex items-center gap-1 focus-visible:ring-2 focus-visible:ring-ring rounded px-1"}
          (icon :plus 12) "Add Line"]]
        [:div {:id "line-items-container" :class "space-y-2"}
         [:div {:class "line-item flex flex-col sm:flex-row items-start sm:items-center gap-2 p-3 bg-muted/30 border border-border rounded-lg"}
          [:select {:name "line_product_id"
                    :class "flex-1 px-3 py-2 bg-card border border-border rounded text-sm font-body text-foreground focus:outline-none focus:ring-2 focus:ring-ring min-w-[180px]"}
           [:option {:value "" :disabled true} "Select product…"]
           (for [p products] [:option {:value (:id p)} (str (:name p) " (" (:sku p) ")")])]
          [:input {:type "number" :name "line_quantity_change" :placeholder "± qty"
                   :class "w-24 px-3 py-2 bg-card border border-border rounded text-sm font-body text-foreground focus:outline-none focus:ring-2 focus:ring-ring tabular-nums"}]
          [:input {:type "text" :name "line_note" :placeholder "line note"
                   :class "flex-1 px-3 py-2 bg-card border border-border rounded text-sm font-body text-foreground placeholder:text-muted-foreground focus:outline-none focus:ring-2 focus:ring-ring"}]
          [:button {:type "button" :onclick "Loom.removeLineItem(this)"
                    :class "remove-line-btn p-2 text-muted-foreground hover:text-destructive transition-colors rounded focus-visible:ring-2 focus-visible:ring-ring hidden"}
           (icon :x 16)]]]]]
       [:div {:class "flex items-center gap-3 pt-2"}
        [:button {:type "submit" :class "inline-flex items-center gap-2 px-5 py-2.5 rounded-lg bg-accent text-on-accent font-body font-semibold text-sm active:scale-y-90 transition-all duration-90 hover:brightness-110 focus-visible:ring-2 focus-visible:ring-ring focus-visible:outline-none"}
         "Record Adjustment"]
        [:button {:type "button" :onclick "Loom.hideAdjustmentForm()"
                  :class "px-5 py-2.5 rounded-lg font-body font-medium text-sm text-foreground border border-border hover:bg-muted transition-colors duration-150 active:scale-y-90 focus-visible:ring-2 focus-visible:ring-ring focus-visible:outline-none"}
         "Cancel"]]]
     ;; History table
     [:div {:class "overflow-x-auto border border-border rounded-lg"}
      [:table {:class "w-full text-sm"}
       [:thead
        [:tr {:class "bg-muted/50 border-b border-border"}
         [:th {:class "text-left px-4 py-3 font-body font-semibold text-xs uppercase tracking-wider text-muted-foreground"} "Date"]
         [:th {:class "text-left px-4 py-3 font-body font-semibold text-xs uppercase tracking-wider text-muted-foreground"} "Reason"]
         [:th {:class "text-left px-4 py-3 font-body font-semibold text-xs uppercase tracking-wider text-muted-foreground hidden md:table-cell"} "Note"]
         [:th {:class "text-center px-4 py-3 font-body font-semibold text-xs uppercase tracking-wider text-muted-foreground"} "Lines"]
         [:th {:class "text-center px-4 py-3 font-body font-semibold text-xs uppercase tracking-wider text-muted-foreground w-20"} ""]]]
       [:tbody {:class "divide-y divide-border"}
        (for [adj adjs]
          [:tr {:key (:id adj) :class "hover:bg-muted/30 transition-colors cursor-pointer"
                :onclick (str "window.location='/adjustments/" (:id adj) "'")}
           [:td {:class "px-4 py-3 font-body text-foreground text-sm whitespace-nowrap"} (format-date (:adjustment_date adj))]
           [:td {:class "px-4 py-3 font-body text-foreground font-medium"} (:reason adj)]
           [:td {:class "px-4 py-3 font-body text-muted-foreground hidden md:table-cell max-w-[200px] truncate"} (:note adj)]
           [:td {:class "px-4 py-3 text-center font-body text-muted-foreground tabular-nums"} (:line_count adj)]
           [:td {:class "px-4 py-3 text-center"}
            [:a {:href (str "/adjustments/" (:id adj))
                 :class "text-xs font-body text-accent hover:underline focus:outline-none focus-visible:ring-2 focus-visible:ring-ring rounded px-2 py-1"}
             "View"]]])]]]]))

;; ── Page: Adjustment Detail ──────────────────────────────

(defn adjustment-detail-page [adj lines]
  (base-page (str "/adjustments/" (:id adj)) "Adjustment Detail"
    [:div
     [:div {:class "flex items-center gap-3 mb-8"}
      [:a {:href "/adjustments" :class "p-2 rounded-lg hover:bg-muted transition-colors focus-visible:ring-2 focus-visible:ring-ring"}
       (icon :chevron-left 18)]
      [:h2 {:class "text-2xl font-heading font-bold text-foreground"}
       "Adjustment " [:span {:class "text-muted-foreground font-mono text-lg"} (:id adj)]]]
     ;; Summary card
     [:div {:class "bg-card border border-border rounded-lg p-6 mb-6"}
      [:div {:class "grid grid-cols-2 md:grid-cols-4 gap-4"}
       [:div
        [:span {:class "text-xs text-muted-foreground font-body uppercase tracking-wider block mb-1"} "Date"]
        [:span {:class "text-sm font-medium text-foreground font-body"} (format-date (:adjustment_date adj))]]
       [:div
        [:span {:class "text-xs text-muted-foreground font-body uppercase tracking-wider block mb-1"} "Reason"]
        [:span {:class "text-sm font-medium text-foreground font-body"} (:reason adj)]]
       [:div
        [:span {:class "text-xs text-muted-foreground font-body uppercase tracking-wider block mb-1"} "Note"]
        [:span {:class "text-sm text-foreground font-body"} (or (:note adj) "—")]]
       [:div
        [:span {:class "text-xs text-muted-foreground font-body uppercase tracking-wider block mb-1"} "Line Items"]
        [:span {:class "text-sm font-semibold text-foreground tabular-nums"} (count lines)]]]]
     ;; Line items
     [:div {:class "bg-card border border-border rounded-lg overflow-hidden"}
      [:div {:class "px-6 py-3 bg-muted/50 border-b border-border"}
       [:h3 {:class "text-sm font-heading font-semibold text-foreground"} "Line Items"]]
      [:table {:class "w-full text-sm"}
       [:thead
        [:tr {:class "border-b border-border bg-muted/25"}
         [:th {:class "text-left px-6 py-2.5 font-body font-semibold text-xs uppercase tracking-wider text-muted-foreground"} "Product"]
         [:th {:class "text-left px-6 py-2.5 font-body font-semibold text-xs uppercase tracking-wider text-muted-foreground hidden sm:table-cell"} "SKU"]
         [:th {:class "text-center px-6 py-2.5 font-body font-semibold text-xs uppercase tracking-wider text-muted-foreground"} "Qty Change"]
         [:th {:class "text-left px-6 py-2.5 font-body font-semibold text-xs uppercase tracking-wider text-muted-foreground hidden md:table-cell"} "Note"]]]
       [:tbody {:class "divide-y divide-border"}
        (for [line lines]
          [:tr {:key (:id line) :class "hover:bg-muted/20 transition-colors"}
           [:td {:class "px-6 py-3 font-body font-medium text-foreground"} (:product_name line)]
           [:td {:class "px-6 py-3 font-body text-muted-foreground hidden sm:table-cell font-mono text-xs"} (:sku line)]
           [:td {:class "px-6 py-3 text-center"} (qty-badge (:quantity_change line))]
           [:td {:class "px-6 py-3 font-body text-muted-foreground hidden md:table-cell text-sm"} (or (:note line) "—")]])]]]]))
