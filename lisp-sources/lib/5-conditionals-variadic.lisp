;; Conditionals which need loop macros to already exist.

;; e.g. and expanded form for (and (eq 1 1) (eq 2 2)):
(cond
  ((not (eq 1 1)) nil)
   ((not (eq 2 2)) nil)
   (t t))


(defmacro and (&rest boolExps)
  `(cond ,@(mapcar (lambda (clause)
    `((not ,clause) nil)) boolExps) (t t)))

(defmacro or (&rest boolExps)
  `(cond ,@(mapcar (lambda (clause)
    `(,clause t)) boolExps) (t nil)))


