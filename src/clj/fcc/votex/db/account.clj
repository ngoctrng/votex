(ns fcc.votex.db.account
  (:require [next.jdbc.sql :as sql]))

(defn save-user!
  [db user]
  (sql/insert! db :users user)
  :ok)

(defn get-user-by
  [db params]
  (-> (sql/find-by-keys db :users params)
      (first)))

(defn get-user-by-email
  [db email]
  (sql/find-by-keys db :users {:email email}))

(defn get-user-by-id
  [db id]
  (-> (sql/get-by-id db :users id)
      (dissoc :password_hash)))

