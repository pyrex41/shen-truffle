(target "sys.shen")

(insert-after bifrost-check-symbol-p symbol?)
(define bifrost-check-symbol-p
  -> (and (symbol? alpha) (not (symbol? true))))

(insert-after bifrost-check-hash hash)
(define bifrost-check-hash
  -> (= (hash [a 1] 97) (hash [a 1.0] 97)))

(insert-after (call if) bifrost-check-hash)
(if (and (bifrost-check-symbol-p) (bifrost-check-hash))
    (output "BIFROST-PASS shen-truffle ~A~%" (version))
    (simple-error "shen-truffle kernel contract failed"))
