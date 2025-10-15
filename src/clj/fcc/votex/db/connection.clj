(ns fcc.votex.db.connection
  (:require [integrant.core :as ig]
            [next.jdbc :as jdbc]
            [next.jdbc.result-set :as rs]
            [hikari-cp.core :refer [make-datasource close-datasource]]))

(defmethod ig/init-key :db.sql/connection
  [_ db-spec]
  (-> db-spec
      (make-datasource)
      (jdbc/with-options {:builder-fn rs/as-unqualified-kebab-maps})))

(defmethod ig/halt-key! :db.sql/connection
  [_ datasource]
  (let [ds (jdbc/get-datasource datasource)]
    (when ds
      (close-datasource ds))))