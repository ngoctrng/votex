(ns fcc.votex.web.controllers.session
  (:require [clojure.spec.alpha :as s]
            [ring.util.response :refer [redirect]]
            [fcc.votex.web.pages.layout :as layout]
            [buddy.hashers :as hashers]
            [fcc.votex.account.core :as account]
            [fcc.votex.db.account :as accountdb]))

(defn login-view
  [request]
  (layout/render request "login.html"))

(defn signup-view
  [request]
  (layout/render request "signup.html" {:flash (:flash request)}))

(defn signup [{:keys [db]}]
  (fn [{:keys [params]}]
    (let [input (-> params
                    (select-keys [:username :email])
                    (assoc :password_hash (hashers/derive (:password params))))
          user (account/create input)]
      (if (s/invalid? user)
        (-> (redirect "/signup") 
            (assoc :flash "Invalid signup credentials, please try again."))
        (do
          (accountdb/save-user! db user)
          (redirect "/login"))))))

(defn login [{:keys [db]}]
  (fn [{:keys [params]}]
    (let [{:keys [email password]} params
          user (first (accountdb/get-user-by-email db email))]
      (cond 
        (nil? user)
        (-> (redirect "/login")
            (assoc :flash "User not found, please try again."))

        (not (hashers/check password (:password_hash user)))
        (-> (redirect "/login")
            (assoc :flash "Invalid password, please try again."))

        :else
        (-> (redirect "/")
            (assoc-in [:session :identity] {:user-id (:id user)}))))))

(defn logout
  [_]
  (-> (redirect "/")
      (assoc :session nil)))