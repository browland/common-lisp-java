(defmacro when (cond &rest forms)
    `(if ,cond
        (progn ,@forms)))

(defmacro unless (cond &rest forms)
    `(if ,cond nil
        (progn ,@forms)))

(defmacro cond (&rest clauses)
  (if (eq (car clauses) nil) nil
    (let ((clause (car clauses)))
      `(if ,(car clause)
        (progn ,@(cdr clause))
        (cond ,@(cdr clauses))))))

(defmacro and (cond1 cond2)
  `(if (eq nil ,cond1) nil ,cond2))

(defmacro or (cond1 cond2)
  `(if ,cond1 t ,cond2))
