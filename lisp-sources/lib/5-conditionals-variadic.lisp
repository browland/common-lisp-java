;; Conditionals which need loop macros to already exist.

(defmacro and (bools)
  `(do ((others (cdr ,bools) (cdr others))
        (curr (car ,bools) (car others)))
    ((cond
      ((not curr) t)
      ((eq others nil) t)) curr)))

(defmacro or (cond1 cond2)
  `(if ,cond1 t ,cond2))

#|
(do ((others (cdr (quote (t t))) (cdr others))
     (curr (car (quote (t t))) (car others)))
  ((cond ((not curr) t) ((eq others nil) t)) curr)))

(let
  ((#:G0 (cdr (quote (t t))))
   (#:G1 (car (quote (t t))))
   (others (cdr (quote (t t))))
   (curr (car (quote (t t)))))
  (block my-loop
    (tagbody
      (if (cond ((not curr) t) ((eq others nil) t)) (return-from my-loop curr))
      nil
      start
      (setq #:G0 (cdr others))
      (setq #:G1 (car others))
      (setq others #:G0)
      (setq curr #:G1)
      (if
        (cond ((not curr) t) ((eq others nil) t))
        (return-from my-loop curr))
      nil
      (go start))))

(do ((others (cdr (quote (t t))) (cdr others))
     (curr (car (quote (t t))) (car others)))
  ((cond ((not curr) t) ((eq others nil) t)) curr))

(let ((#:G6 (cdr (quote (t t))))
      (#:G7 (car (quote (t t))))
      (others (cdr (quote (t t))))
      (curr (car (quote (t t)))))
  (block my-loop
    (tagbody
      (if cond (return-from my-loop ((not curr) t)))
      (if (not (eq (curr) nil)) curr)
      start
      (setq #:G6 (cdr others))
      (setq #:G7 (car others))
      (setq others #:G6)
      (setq curr #:G7)
      (if cond (return-from my-loop ((not curr) t)))
      curr
      (go start))))
|#