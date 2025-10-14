(ns fcc.votex.web.controllers.poll
  (:require [clojure.spec.alpha :as s]
            [clojure.tools.logging :as log]
            [fcc.votex.web.pages.layout :as layout]
            [ring.util.response :refer [redirect]]
            [fcc.votex.poll.core :as p]
            [fcc.votex.db.poll :as polldb])
  (:import (java.util UUID)))

(defn new 
  [request]
  (layout/render request "new-poll.html"))

(defn create [{:keys [db]}]
  (fn [{:keys [params identity]}]
    (let [user-id (:id identity)
          params (assoc params :id (str (UUID/randomUUID)) :user-id user-id)] 
      (cond
        (s/invalid? (p/create params))
        (do
          (log/info "create poll with invalid params" :error (s/explain-data ::p/poll params))
          (-> (redirect "/polls/new") (assoc :flash "Invalid form data")))
      
        (= :ok (polldb/save-poll! db params))
        (redirect (str "/polls/" (:id params)))))))