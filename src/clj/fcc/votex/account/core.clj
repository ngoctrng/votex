(ns fcc.votex.account.core
  (:require [clojure.spec.alpha :as s]))

(s/def ::username string?)
(s/def ::email (s/and string? #(re-matches #".+@.+\..+" %)))
(s/def ::password_hash string?)
(s/def ::user 
  (s/keys :req-un [::username ::email ::password_hash]))

(defn create 
  [{:keys [username email password_hash]}]
  (s/conform ::user 
             {:username username
              :email email
              :password_hash password_hash}))