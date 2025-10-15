(ns fcc.votex.db.poll
  (:require [next.jdbc.sql :as sql]
            [next.jdbc :as jdbc]
            [camel-snake-kebab.core :as csk]
            [camel-snake-kebab.extras :as cske]))

(defn extract-options
  [{:keys [id options] :as _params}]
  (map (fn [opt] {:poll_id id :option_text opt}) options))

(defn save-poll!
  [db params]
  (let [params (cske/transform-keys csk/->snake_case params)]
    (next.jdbc/with-transaction [tx db]
      (sql/insert! tx :polls (select-keys params [:id :question_text :user_id]))
      (sql/insert-multi! tx :poll_options (extract-options params)))
    :ok))

(defn get-poll-by-id
  [db id uid]
  (let [poll (-> (sql/get-by-id db :polls id))
        options (sql/find-by-keys db :poll_options {:poll_id id})
        vote (first (sql/find-by-keys db :votes {:poll_id id :user_id uid}))] 
    (when poll
      (let [voted? #(assoc % :voted (= (:id %) (:option-id vote)))
            options (if vote (map voted? options) options)]
        (assoc poll :options options)))))

(defn record-vote!
  [db params]
  (let [params (cske/transform-keys csk/->snake_case params)]
    (sql/insert! db :votes params)
    :ok))