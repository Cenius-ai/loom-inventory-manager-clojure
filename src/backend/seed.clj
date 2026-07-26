(ns backend.seed
  "Standalone seed entry point. Seeds the database then exits — never starts the server."
  (:require [backend.db :as db])
  (:gen-class))

(defn -main
  [& _args]
  (println "Loom seed: initializing database…")
  (let [ds (db/datasource)]
    (db/init! ds))
  (println "Seeding complete.")
  (System/exit 0))
