document.addEventListener("DOMContentLoaded", () => {
    const chavePixInput = document.querySelector("#chavePix");
    const tipoChaveSelect = document.querySelector("#tipoChave");
    const valorInput = document.querySelector("#valor");
    const form = document.querySelector(".pix-form");
    const copyButton = document.querySelector("#copyCodeButton");
    const copyCodeInput = document.querySelector("#copyCodeInput");
    const currentYear = document.querySelector("#currentYear");
    const summaryValor = document.querySelector("#summaryValor");
    const cronometroEl = document.querySelector("#cronometro");
    const expiracaoBar = document.querySelector(".expiracao-bar");
    const btnCancelar = document.querySelector("#btnCancelar");
    const btnPago = document.querySelector("#btnPago");

    if (currentYear) {
        currentYear.textContent = String(new Date().getFullYear());
    }

    const normalizePhoneDigits = (value) => {
        let digits = value.replace(/\D/g, "");

        if (digits.startsWith("55") && digits.length > 11) {
            digits = digits.slice(2);
        }

        return digits.slice(0, 11);
    };

    const applyPhoneMask = (value) => {
        const digits = normalizePhoneDigits(value);

        if (!digits) {
            return "";
        }

        if (digits.length <= 2) {
            return `(${digits}`;
        }

        if (digits.length <= 7) {
            return `(${digits.slice(0, 2)}) ${digits.slice(2)}`;
        }

        return `(${digits.slice(0, 2)}) ${digits.slice(2, 7)}-${digits.slice(7, 11)}`;
    };

    const applyCpfCnpjMask = (value) => {
        const digits = value.replace(/\D/g, "").slice(0, 14);

        if (digits.length <= 11) {
            // Máscara de CPF: 000.000.000-00
            return digits
                .replace(/(\d{3})(\d)/, "$1.$2")
                .replace(/(\d{3})(\d)/, "$1.$2")
                .replace(/(\d{3})(\d{1,2})$/, "$1-$2");
        }

        // Máscara de CNPJ: 00.000.000/0000-00
        return digits
            .replace(/(\d{2})(\d)/, "$1.$2")
            .replace(/(\d{3})(\d)/, "$1.$2")
            .replace(/(\d{3})(\d)/, "$1/$2")
            .replace(/(\d{4})(\d{1,2})$/, "$1-$2");
    };

    const PLACEHOLDERS_POR_TIPO = {
        CPF_CNPJ: "000.000.000-00 ou 00.000.000/0000-00",
        CELULAR: "(00) 00000-0000",
        EMAIL: "seuemail@exemplo.com",
        ALEATORIA: "Chave aleatória (UUID)"
    };

    // Aplica a máscara certa de acordo com o tipo de chave selecionado.
    // CPF/CNPJ e Celular ganham máscara; e-mail e chave aleatória ficam como digitados
    // (mascarar esses dois corromperia a chave).
    const aplicarMascaraPorTipo = (tipo, valorBruto) => {
        switch (tipo) {
            case "CPF_CNPJ":
                return applyCpfCnpjMask(valorBruto);
            case "CELULAR":
                return applyPhoneMask(valorBruto);
            default:
                return valorBruto;
        }
    };

    const atualizarPlaceholderChave = () => {
        if (!chavePixInput || !tipoChaveSelect) {
            return;
        }

        chavePixInput.placeholder = PLACEHOLDERS_POR_TIPO[tipoChaveSelect.value]
            || "Selecione o tipo da chave ao lado";
    };

    if (chavePixInput) {
        chavePixInput.addEventListener("input", (event) => {
            const tipo = tipoChaveSelect ? tipoChaveSelect.value : "";
            event.target.value = aplicarMascaraPorTipo(tipo, event.target.value);
        });
    }

    if (tipoChaveSelect) {
        tipoChaveSelect.addEventListener("change", () => {
            atualizarPlaceholderChave();

            // Reaplica a máscara certa em cima do que já tinha sido digitado
            if (chavePixInput) {
                chavePixInput.value = aplicarMascaraPorTipo(tipoChaveSelect.value, chavePixInput.value);
            }
        });

        atualizarPlaceholderChave();
    }

    const extractCurrencyDigits = (value) => value.replace(/\D/g, "");

    const formatCurrencyFromDigits = (digits) => {
        if (!digits) {
            return "";
        }

        const number = Number(digits) / 100;

        return number.toLocaleString("pt-BR", {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        });
    };

    const parseCurrencyToBackendValue = (value) => {
        if (!value) {
            return "";
        }

        const digits = extractCurrencyDigits(value);

        if (!digits) {
            return "";
        }

        return (Number(digits) / 100).toFixed(2);
    };

    const formatInitialCurrencyValue = (value) => {
        if (!value) {
            return "";
        }

        const trimmedValue = String(value).trim();

        if (!trimmedValue) {
            return "";
        }

        if (/^\d+$/.test(trimmedValue)) {
            return formatCurrencyFromDigits(trimmedValue);
        }

        const normalized = trimmedValue
            .replace(/\s/g, "")
            .replace(/\./g, "")
            .replace(",", ".");

        const parsed = Number(normalized);

        if (Number.isNaN(parsed)) {
            return trimmedValue;
        }

        return parsed.toLocaleString("pt-BR", {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        });
    };

    // Formata um valor numérico "puro" (número JS ou string com ponto decimal,
    // ex.: 2, 2.5, "2.00"), como o que vem no campo "valor" da resposta da API.
    // Não confundir com formatInitialCurrencyValue, que espera dígitos de centavos.
    const formatReaisNumber = (numero) => {
        if (numero === null || numero === undefined || numero === "") {
            return "";
        }

        const valorNumerico = typeof numero === "number" ? numero : parseFloat(numero);

        if (Number.isNaN(valorNumerico)) {
            return "";
        }

        return valorNumerico.toLocaleString("pt-BR", {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        });
    };

    if (valorInput) {
        valorInput.value = formatInitialCurrencyValue(valorInput.value);

        valorInput.addEventListener("input", (event) => {
            const digits = extractCurrencyDigits(event.target.value);
            event.target.value = formatCurrencyFromDigits(digits);
        });

        valorInput.addEventListener("blur", (event) => {
            const digits = extractCurrencyDigits(event.target.value);

            if (!digits) {
                event.target.value = "";
                return;
            }

            event.target.value = formatCurrencyFromDigits(digits);
        });
    }

    if (summaryValor) {
        summaryValor.textContent = formatInitialCurrencyValue(summaryValor.textContent);
    }

    // =========================
    // Cronômetro de expiração
    // =========================
    // O prazo real é controlado pelo back-end (LimpezaCobrancasExpiradasJob);
    // aqui é só a representação visual, calculada a partir do "expiraEm" que
    // a API devolve junto com a cobrança.
    let cronometroInterval = null;
    let cobrancaAtualId = null;

    const pararCronometro = () => {
        if (cronometroInterval) {
            window.clearInterval(cronometroInterval);
            cronometroInterval = null;
        }
    };

    const formatarTempo = (segundosTotais) => {
        const minutos = Math.floor(segundosTotais / 60);
        const segundos = segundosTotais % 60;
        return `${String(minutos).padStart(2, "0")}:${String(segundos).padStart(2, "0")}`;
    };

    const definirAcoesHabilitadas = (habilitadas) => {
        if (btnCancelar) btnCancelar.disabled = !habilitadas;
        if (btnPago) btnPago.disabled = !habilitadas;
    };

    const marcarCobrancaExpirada = () => {
        pararCronometro();
        if (cronometroEl) {
            cronometroEl.textContent = "Expirado";
        }
        if (expiracaoBar) {
            expiracaoBar.classList.remove("is-paid");
            expiracaoBar.classList.add("is-expired");
        }
        definirAcoesHabilitadas(false);
    };

    const iniciarCronometro = (expiraEmISO) => {
        pararCronometro();

        if (!expiraEmISO) {
            return;
        }

        definirAcoesHabilitadas(true);
        if (expiracaoBar) {
            expiracaoBar.classList.remove("is-expired", "is-paid");
        }

        const expiraEmMs = new Date(expiraEmISO).getTime();

        const atualizar = () => {
            const restanteMs = expiraEmMs - Date.now();

            if (restanteMs <= 0) {
                marcarCobrancaExpirada();
                return;
            }

            if (cronometroEl) {
                cronometroEl.textContent = formatarTempo(Math.ceil(restanteMs / 1000));
            }
        };

        atualizar();
        cronometroInterval = window.setInterval(atualizar, 1000);
    };

    const atualizarStatusCobranca = async (acao, rotuloConcluido) => {
        if (!cobrancaAtualId) {
            return;
        }

        try {
            const response = await fetch(`/api/cobrancas-pix/${cobrancaAtualId}/${acao}`, {
                method: "PATCH"
            });

            if (response.status === 404) {
                alert("Essa cobrança já expirou e foi removida do sistema.");
                marcarCobrancaExpirada();
                return;
            }

            if (!response.ok) {
                alert("Não foi possível atualizar o status da cobrança.");
                return;
            }

            pararCronometro();

            if (cronometroEl) {
                cronometroEl.textContent = rotuloConcluido;
            }

            if (expiracaoBar) {
                expiracaoBar.classList.remove("is-expired", "is-paid");
                expiracaoBar.classList.add(acao === "pagar" ? "is-paid" : "is-expired");
            }

            definirAcoesHabilitadas(false);
        } catch (error) {
            console.error("Erro ao atualizar status da cobrança:", error);
            alert("Não foi possível conectar ao servidor backend.");
        }
    };

    if (btnCancelar) {
        btnCancelar.addEventListener("click", () => atualizarStatusCobranca("cancelar", "Cancelado"));
    }

    if (btnPago) {
        btnPago.addEventListener("click", () => atualizarStatusCobranca("pagar", "Pago"));
    }

    if (form) {
        form.addEventListener("submit", async (event) => {
            event.preventDefault();

            let valorTratado = valorInput ? parseCurrencyToBackendValue(valorInput.value) : "0.00";

            const dadosRequest = {
                chavePix: chavePixInput ? chavePixInput.value.trim() : "",
                tipoChave: tipoChaveSelect ? tipoChaveSelect.value : null,
                nomeRecebedor: document.querySelector("#nomeRecebedor").value,
                cidadeRecebedor: document.querySelector("#cidadeRecebedor").value,
                valor: parseFloat(valorTratado)
            };

            try {
                const response = await fetch("/api/cobrancas-pix", {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify(dadosRequest)
                });

                if (response.ok) {
                    const cobrancaResponse = await response.json();

                    cobrancaAtualId = cobrancaResponse.id;
                    iniciarCronometro(cobrancaResponse.expiraEm);

                    const qrCodeImg = document.querySelector(".qr-code-img");
                    if (qrCodeImg) {
                        qrCodeImg.src = "data:image/png;base64," + cobrancaResponse.qrCodeBase64;
                    }

                    if (copyCodeInput) {
                        copyCodeInput.value = cobrancaResponse.codigoCopiaECola || "";
                    }

                    if (summaryValor) {
                        const valorParaExibir = (cobrancaResponse.valor !== undefined && cobrancaResponse.valor !== null)
                            ? cobrancaResponse.valor
                            : valorTratado;
                        summaryValor.textContent = formatReaisNumber(valorParaExibir);
                    }

                    const summaryRecebedor = document.querySelector("#summaryRecebedor");
                    if (summaryRecebedor) {
                        summaryRecebedor.textContent = dadosRequest.nomeRecebedor;
                    }

                    const summaryTxid = document.querySelector("#summaryTxid");
                    if (summaryTxid) {
                        summaryTxid.textContent = cobrancaResponse.txid;
                    }

                    const resultEmpty = document.querySelector(".result-empty");
                    if (resultEmpty) {
                        resultEmpty.style.display = "none";
                    }

                    const resultContent = document.querySelector(".result-content");
                    if (resultContent) {
                        resultContent.style.display = "block";
                    }

                    const panelResult = document.querySelector(".panel-result");
                    if (panelResult) {
                        panelResult.classList.add("has-result");
                    }

                } else {
                    alert("Erro interno no servidor (Status: " + response.status + "). Verifique os logs do console Java.");
                }
            } catch (error) {
                console.error("Erro na comunicação com a API:", error);
                alert("Não foi possível conectar ao servidor backend.");
            }
        });
    }

    if (copyButton && copyCodeInput) {
        const defaultButtonHTML = copyButton.innerHTML;
        let resetTimer;

        const showCopyFeedback = () => {
            copyButton.classList.add("is-success");
            copyButton.innerHTML = '<i class="fa-solid fa-check" aria-hidden="true"></i><span>Copiado!</span>';

            window.clearTimeout(resetTimer);
            resetTimer = window.setTimeout(() => {
                copyButton.classList.remove("is-success");
                copyButton.innerHTML = defaultButtonHTML;
            }, 2000);
        };

        const copyText = async () => {
            const text = copyCodeInput.value.trim();

            if (!text) {
                return;
            }

            try {
                await navigator.clipboard.writeText(text);
                showCopyFeedback();
            } catch (error) {
                copyCodeInput.focus();
                copyCodeInput.select();

                const copied = document.execCommand("copy");

                if (copied) {
                    showCopyFeedback();
                }
            }
        };

        copyButton.addEventListener("click", copyText);
    }
});