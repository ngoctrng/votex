(ns fcc.votex.poll.core
  (:require [clojure.spec.alpha :as s]))

(s/def ::id string?)
(s/def ::question-text string?)
(s/def ::user-id int?)
(s/def ::options (s/coll-of string?))
(s/def ::poll 
  (s/keys :req-un [::id ::question-text ::user-id ::options]))

(defn create 
  [params]
  (s/conform ::poll params))