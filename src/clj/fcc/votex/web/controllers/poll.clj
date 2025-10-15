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

(defn view 
  [{:keys [db]}]
  (fn [request]
    (let [pid (get-in request [:path-params :id])
          user-id (get-in request [:identity :id])
          poll (polldb/get-poll-by-id db pid user-id)]
      (if poll
        (layout/render request "poll.html" {:poll poll})
        (-> (redirect "/polls")
            (assoc :flash "Poll not found"))))))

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
        (redirect (str "/polls/view/" (:id params)))))))

(defn vote 
  [{:keys [db]}]
  (fn [request]
    (let [pid (get-in request [:path-params :id])
          option-id (get-in request [:params :option-id])
          user-id (get-in request [:identity :id])]
      (if (= :ok (polldb/record-vote! db {:poll-id pid :option-id option-id :user-id user-id}))
        (redirect (str "/polls/view/" pid))
        (-> (redirect (str "/polls/view/" pid))
            (assoc :flash "Error voting, please try again"))))))