(ns fcc.votex.env
  (:require [clojure.tools.logging :as log]))

(def defaults
  {:init       (fn []
                 (log/info "\n-=[votex starting]=-"))
   :start      (fn []
                 (log/info "\n-=[votex started successfully]=-"))
   :stop       (fn []
                 (log/info "\n-=[votex has shut down successfully]=-"))
   :middleware (fn [handler _] handler)
   :opts       {:profile :prod}})
