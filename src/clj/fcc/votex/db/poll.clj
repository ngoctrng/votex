(ns fcc.votex.db.poll
  (:require [next.jdbc.sql :as sql]
            [next.jdbc :as jdbc]))

(defn- extract-options
  [options]
  (map (fn [text] {:text text}) options))

(defn save-poll!
  [db {:keys [id question-text user-id options]}]
  (let [options (map extract-options options)]
    (next.jdbc/with-transaction [tx db]
      (sql/insert! tx :polls {:id id
                              :user_id user-id
                              :question_text question-text})
      (sql/insert-multi! tx :poll_options options))
    :ok))